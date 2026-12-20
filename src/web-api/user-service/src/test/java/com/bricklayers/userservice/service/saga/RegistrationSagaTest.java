package com.bricklayers.userservice.service.saga;

import com.bricklayers.userservice.exception.ErrorCode;
import com.bricklayers.userservice.exception.KeycloakException;
import com.bricklayers.userservice.i18n.I18nMessage;
import com.bricklayers.userservice.keycloak.KeycloakAdminClient;
import com.bricklayers.userservice.mapper.RegistrationMapper;
import com.bricklayers.userservice.messaging.UserEventType;
import com.bricklayers.userservice.model.Registration;
import com.bricklayers.userservice.model.RegistrationStatus;
import com.bricklayers.userservice.model.Role;
import com.bricklayers.userservice.model.User;
import com.bricklayers.userservice.repository.RegistrationRepository;
import com.bricklayers.userservice.repository.UserRepository;
import com.bricklayers.userservice.service.OutboxService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegistrationSagaTest {

    private final RegistrationRepository registrationRepository = mock(RegistrationRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final KeycloakAdminClient keycloak = mock(KeycloakAdminClient.class);
    private final OutboxService outboxService = mock(OutboxService.class);
    private final Map<UUID, User> users = new HashMap<>();

    private RegistrationSaga saga;
    private Registration registration;
    private UUID keycloakUserId;

    @BeforeEach
    void setUp() {
        saga = new RegistrationSaga(registrationRepository, userRepository, keycloak,
                Mappers.getMapper(RegistrationMapper.class), outboxService, new TransactionTemplate(new NoOpTransactionManager()));
        keycloakUserId = UUID.randomUUID();
        registration = Registration.builder()
                .id(UUID.randomUUID())
                .email("bob@test.local")
                .firstName("Bob")
                .lastName("Builder")
                .role(Role.BUILDER)
                .status(RegistrationStatus.ACCOUNT_CREATED)
                .keycloakUserId(keycloakUserId)
                .createdAt(Instant.now())
                .build();
        when(registrationRepository.findById(registration.getId())).thenReturn(Optional.of(registration));
        when(userRepository.findById(any())).thenAnswer(call -> Optional.ofNullable(users.get(call.<UUID>getArgument(0))));
        when(userRepository.save(any())).thenAnswer(call -> {
            User user = call.getArgument(0);
            users.put(user.getId(), user);
            return user;
        });
        org.mockito.Mockito.doAnswer(call -> users.remove(call.<User>getArgument(0).getId()))
                .when(userRepository).delete(any(User.class));
    }

    @Test
    void completesAllStepsAndEnablesTheAccountLast() {
        saga.advance(registration.getId());

        assertThat(registration.getStatus()).isEqualTo(RegistrationStatus.COMPLETED);
        assertThat(users.get(keycloakUserId).getRoles()).containsExactly(Role.BUILDER);
        verify(keycloak).addRealmRoles(keycloakUserId, Set.of(Role.BUILDER));
        verify(outboxService).saveUserEvent(eq(UserEventType.USER_REGISTERED), any());
        verify(keycloak).setEnabled(keycloakUserId, true);
    }

    @Test
    void retriesAFailingStepAndCompensatesAfterMaxAttempts() {
        doThrow(new KeycloakException("Keycloak is down")).when(keycloak).setEnabled(keycloakUserId, true);

        for (int attempt = 1; attempt < RegistrationSaga.MAX_ATTEMPTS; attempt++) {
            saga.advance(registration.getId());
            assertThat(registration.getStatus()).isEqualTo(RegistrationStatus.PROFILE_CREATED);
            assertThat(registration.getAttempts()).isEqualTo(attempt);
        }
        saga.advance(registration.getId());
        assertThat(registration.getStatus()).isEqualTo(RegistrationStatus.COMPENSATING);

        saga.advance(registration.getId());

        assertThat(registration.getStatus()).isEqualTo(RegistrationStatus.FAILED);
        I18nMessage reason = I18nMessage.decode(registration.getFailureReason());
        assertThat(reason.key()).isEqualTo(RegistrationSaga.ROLLED_BACK);
        assertThat(reason.cause().key()).isEqualTo(ErrorCode.IDENTITY_PROVIDER_UNAVAILABLE.detailKey());
        assertThat(users).doesNotContainKey(keycloakUserId);
        verify(keycloak).deleteUser(keycloakUserId);
        verify(outboxService).saveUserEvent(eq(UserEventType.USER_DELETED), any());
    }

    @Test
    void keepsRetryingTheCompensationUntilItSucceeds() {
        registration.setStatus(RegistrationStatus.COMPENSATING);
        registration.setFailureReason("role assignment failed");
        doThrow(new KeycloakException("Keycloak is down"))
                .doNothing()
                .when(keycloak).deleteUser(keycloakUserId);

        saga.advance(registration.getId());
        assertThat(registration.getStatus()).isEqualTo(RegistrationStatus.COMPENSATING);
        assertThat(registration.getAttempts()).isEqualTo(1);
        assertThat(registration.getNextAttemptAt()).isAfter(Instant.now());

        saga.advance(registration.getId());
        assertThat(registration.getStatus()).isEqualTo(RegistrationStatus.FAILED);
    }

    @Test
    void pendingRegistrationWithoutKeycloakAccountFailsWithoutCompensation() {
        registration.setStatus(RegistrationStatus.PENDING);
        registration.setKeycloakUserId(null);
        registration.setCreatedAt(Instant.now().minus(RegistrationSaga.IN_FLIGHT_TIMEOUT).minusSeconds(1));
        when(keycloak.findUserIdByEmail("bob@test.local")).thenReturn(Optional.empty());

        saga.advance(registration.getId());

        assertThat(registration.getStatus()).isEqualTo(RegistrationStatus.FAILED);
        assertThat(registration.getFailureReason()).isEqualTo(RegistrationSaga.ACCOUNT_NOT_CREATED);
        verify(keycloak, never()).deleteUser(any());
    }

    @Test
    void pendingRegistrationAdoptsTheAccountCreatedBeforeACrash() {
        registration.setStatus(RegistrationStatus.PENDING);
        registration.setKeycloakUserId(null);
        registration.setCreatedAt(Instant.now().minus(RegistrationSaga.IN_FLIGHT_TIMEOUT).minusSeconds(1));
        when(keycloak.findUserIdByEmail("bob@test.local")).thenReturn(Optional.of(keycloakUserId));

        saga.advance(registration.getId());

        assertThat(registration.getStatus()).isEqualTo(RegistrationStatus.COMPLETED);
        assertThat(registration.getKeycloakUserId()).isEqualTo(keycloakUserId);
    }

    private static final class NoOpTransactionManager implements PlatformTransactionManager {

        @Override
        public TransactionStatus getTransaction(TransactionDefinition definition) {
            return new SimpleTransactionStatus();
        }

        @Override
        public void commit(TransactionStatus status) {
        }

        @Override
        public void rollback(TransactionStatus status) {
        }
    }
}
