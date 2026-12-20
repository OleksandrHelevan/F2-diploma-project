package com.bricklayers.userservice.service.saga;

import com.bricklayers.userservice.exception.BusinessException;
import com.bricklayers.userservice.i18n.I18nMessage;
import com.bricklayers.userservice.keycloak.KeycloakAdminClient;
import com.bricklayers.userservice.mapper.RegistrationMapper;
import com.bricklayers.userservice.messaging.UserEventType;
import com.bricklayers.userservice.model.Registration;
import com.bricklayers.userservice.model.RegistrationStatus;
import com.bricklayers.userservice.model.User;
import com.bricklayers.userservice.repository.RegistrationRepository;
import com.bricklayers.userservice.repository.UserRepository;
import com.bricklayers.userservice.service.OutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  RegistrationSaga
  @version  1.0.0
  @since 12.12.2026
*/
@Slf4j
@Component
@RequiredArgsConstructor
public class RegistrationSaga {

    public static final int MAX_ATTEMPTS = 5;
    public static final Duration IN_FLIGHT_TIMEOUT = Duration.ofSeconds(30);
    public static final String ACCOUNT_NOT_CREATED = "registration.failure.account-not-created";
    public static final String ROLLED_BACK = "registration.failure.rolled-back";
    public static final String UNKNOWN_REASON = "registration.failure.unknown";
    public static final String UNEXPECTED_ERROR = "registration.failure.unexpected";

    private static final Duration MAX_BACKOFF = Duration.ofMinutes(1);
    private static final int MAX_STEPS_PER_RUN = 10;
    private static final int MAX_REASON_LENGTH = 500;

    private final RegistrationRepository registrationRepository;
    private final UserRepository userRepository;
    private final KeycloakAdminClient keycloak;
    private final RegistrationMapper registrationMapper;
    private final OutboxService outboxService;
    private final TransactionTemplate transactionTemplate;

    public void advance(UUID registrationId) {
        for (int step = 0; step < MAX_STEPS_PER_RUN; step++) {
            Registration registration = load(registrationId);
            if (registration.getStatus().isTerminal()) {
                return;
            }
            try {
                if (!execute(registration)) {
                    return;
                }
            } catch (RuntimeException e) {
                recordFailure(registrationId, e);
                return;
            }
        }
    }

    public void accountCreated(UUID registrationId, UUID keycloakUserId) {
        update(registrationId, RegistrationStatus.PENDING, registration -> {
            registration.setKeycloakUserId(keycloakUserId);
            moveTo(registration, RegistrationStatus.ACCOUNT_CREATED);
        });
    }

    public void reject(UUID registrationId, I18nMessage reason) {
        update(registrationId, RegistrationStatus.PENDING, registration -> {
            moveTo(registration, RegistrationStatus.FAILED);
            registration.setFailureReason(trim(reason.encode()));
        });
    }

    private boolean execute(Registration registration) {
        UUID keycloakUserId = registration.getKeycloakUserId();
        return switch (registration.getStatus()) {
            case PENDING -> resolvePending(registration);
            case ACCOUNT_CREATED -> {
                keycloak.addRealmRoles(keycloakUserId, Set.of(registration.getRole()));
                yield update(registration.getId(), RegistrationStatus.ACCOUNT_CREATED,
                        r -> moveTo(r, RegistrationStatus.ROLE_ASSIGNED));
            }
            case ROLE_ASSIGNED -> createProfile(registration.getId());
            case PROFILE_CREATED -> {
                keycloak.setEnabled(keycloakUserId, true);
                yield update(registration.getId(), RegistrationStatus.PROFILE_CREATED,
                        r -> moveTo(r, RegistrationStatus.COMPLETED));
            }
            case COMPENSATING -> compensate(registration);
            case COMPLETED, FAILED -> false;
        };
    }

    private boolean resolvePending(Registration registration) {
        if (registration.getCreatedAt().isAfter(Instant.now().minus(IN_FLIGHT_TIMEOUT))) {
            return false;
        }
        return keycloak.findUserIdByEmail(registration.getEmail())
                .map(keycloakUserId -> {
                    accountCreated(registration.getId(), keycloakUserId);
                    return true;
                })
                .orElseGet(() -> {
                    reject(registration.getId(), I18nMessage.of(ACCOUNT_NOT_CREATED));
                    return false;
                });
    }

    private boolean createProfile(UUID registrationId) {
        Boolean created = transactionTemplate.execute(status -> {
            Registration registration = registrationRepository.findById(registrationId).orElseThrow();
            if (registration.getStatus() != RegistrationStatus.ROLE_ASSIGNED) {
                return false;
            }
            User profile = registrationMapper.toUser(registration);
            User user = userRepository.findById(profile.getId())
                    .map(existing -> {
                        existing.setEmail(profile.getEmail());
                        existing.setFirstName(profile.getFirstName());
                        existing.setLastName(profile.getLastName());
                        existing.setPhoneNumber(profile.getPhoneNumber());
                        existing.getRoles().add(registration.getRole());
                        return existing;
                    })
                    .orElse(profile);
            userRepository.save(user);
            outboxService.saveUserEvent(UserEventType.USER_REGISTERED, user);
            moveTo(registration, RegistrationStatus.PROFILE_CREATED);
            return true;
        });
        return Boolean.TRUE.equals(created);
    }

    private boolean compensate(Registration registration) {
        UUID keycloakUserId = registration.getKeycloakUserId() != null
                ? registration.getKeycloakUserId()
                : keycloak.findUserIdByEmail(registration.getEmail()).orElse(null);
        if (keycloakUserId != null) {
            keycloak.deleteUser(keycloakUserId);
        }
        transactionTemplate.executeWithoutResult(status -> {
            Registration current = registrationRepository.findById(registration.getId()).orElseThrow();
            if (keycloakUserId != null) {
                userRepository.findById(keycloakUserId).ifPresent(user -> {
                    outboxService.saveUserEvent(UserEventType.USER_DELETED, user);
                    userRepository.delete(user);
                });
            }
            String reason = current.getFailureReason();
            moveTo(current, RegistrationStatus.FAILED);
            current.setFailureReason(trim(I18nMessage.wrap(ROLLED_BACK, reason == null ? UNKNOWN_REASON : reason).encode()));
        });
        log.info("Registration {} rolled back", registration.getId());
        return false;
    }

    private void recordFailure(UUID registrationId, RuntimeException error) {
        log.warn("Registration {} step failed", registrationId, error);
        try {
            transactionTemplate.executeWithoutResult(status -> {
                Registration registration = registrationRepository.findById(registrationId).orElseThrow();
                int attempts = registration.getAttempts() + 1;
                registration.setAttempts(attempts);
                registration.setFailureReason(trim(failureReason(error).encode()));
                if (registration.getStatus() != RegistrationStatus.COMPENSATING && attempts >= MAX_ATTEMPTS) {
                    registration.setStatus(RegistrationStatus.COMPENSATING);
                    registration.setAttempts(0);
                    registration.setNextAttemptAt(Instant.now());
                } else {
                    registration.setNextAttemptAt(Instant.now().plus(backoff(attempts)));
                }
            });
        } catch (RuntimeException e) {
            log.error("Could not record the failure of registration {}", registrationId, e);
        }
    }

    private static I18nMessage failureReason(RuntimeException error) {
        return error instanceof BusinessException business
                ? business.toI18nMessage()
                : I18nMessage.of(UNEXPECTED_ERROR);
    }

    private Registration load(UUID registrationId) {
        return transactionTemplate.execute(status -> registrationRepository.findById(registrationId).orElseThrow());
    }

    private boolean update(UUID registrationId, RegistrationStatus expected, Consumer<Registration> change) {
        try {
            Boolean updated = transactionTemplate.execute(status -> {
                Registration registration = registrationRepository.findById(registrationId).orElseThrow();
                if (registration.getStatus() != expected) {
                    return false;
                }
                change.accept(registration);
                return true;
            });
            return Boolean.TRUE.equals(updated);
        } catch (OptimisticLockingFailureException e) {
            return false;
        }
    }

    private static void moveTo(Registration registration, RegistrationStatus status) {
        registration.setStatus(status);
        registration.setAttempts(0);
        registration.setFailureReason(null);
        registration.setNextAttemptAt(status.isTerminal() ? null : Instant.now().plus(IN_FLIGHT_TIMEOUT));
    }

    private static Duration backoff(int attempts) {
        Duration delay = Duration.ofSeconds(1L << Math.min(attempts, 6));
        return delay.compareTo(MAX_BACKOFF) > 0 ? MAX_BACKOFF : delay;
    }

    private static String trim(String reason) {
        if (reason == null) {
            return null;
        }
        return reason.length() <= MAX_REASON_LENGTH ? reason : reason.substring(0, MAX_REASON_LENGTH);
    }
}
