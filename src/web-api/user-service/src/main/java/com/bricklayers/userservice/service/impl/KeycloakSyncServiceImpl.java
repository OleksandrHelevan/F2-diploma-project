package com.bricklayers.userservice.service.impl;

import com.bricklayers.userservice.keycloak.KeycloakAdminClient;
import com.bricklayers.userservice.keycloak.KeycloakUser;
import com.bricklayers.userservice.messaging.UserEventType;
import com.bricklayers.userservice.model.RegistrationStatus;
import com.bricklayers.userservice.model.User;
import com.bricklayers.userservice.repository.RegistrationRepository;
import com.bricklayers.userservice.repository.UserRepository;
import com.bricklayers.userservice.security.UserActivityTracker;
import com.bricklayers.userservice.service.KeycloakSyncService;
import com.bricklayers.userservice.service.OutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KeycloakSyncServiceImpl
  @version  1.0.0
  @since 12.12.2026
*/
@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakSyncServiceImpl implements KeycloakSyncService {

    private final KeycloakAdminClient keycloak;
    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;
    private final OutboxService outboxService;
    private final UserActivityTracker activityTracker;
    private final TransactionTemplate transactionTemplate;

    @Override
    public void reconcile(UUID userId) {
        if (registrationRepository.existsByKeycloakUserIdAndStatusIn(userId, RegistrationStatus.ACTIVE)) {
            return;
        }
        Optional<KeycloakUser> keycloakUser = keycloak.findUser(userId);
        transactionTemplate.executeWithoutResult(status -> {
            Optional<User> local = userRepository.findById(userId);
            if (keycloakUser.isEmpty()) {
                local.ifPresent(this::deleteProfile);
                return;
            }
            KeycloakUser source = keycloakUser.get();
            if (source.email() == null) {
                return;
            }
            User user = local.orElseGet(() -> User.builder().id(userId).build());
            boolean changed = apply(source, user);
            if (local.isEmpty() || changed) {
                userRepository.save(user);
                outboxService.saveUserEvent(local.isEmpty() ? UserEventType.USER_REGISTERED : UserEventType.USER_UPDATED, user);
                log.info("Profile {} synchronized from Keycloak", userId);
            }
        });
        activityTracker.forget(userId);
    }

    private void deleteProfile(User user) {
        outboxService.saveUserEvent(UserEventType.USER_DELETED, user);
        userRepository.delete(user);
        log.info("Profile {} deleted because the Keycloak user no longer exists", user.getId());
    }

    private boolean apply(KeycloakUser source, User user) {
        boolean changed = false;
        String email = source.email().toLowerCase(Locale.ROOT);
        if (!Objects.equals(user.getEmail(), email)) {
            user.setEmail(email);
            changed = true;
        }
        if (source.firstName() != null && !Objects.equals(user.getFirstName(), source.firstName())) {
            user.setFirstName(source.firstName());
            changed = true;
        }
        if (source.lastName() != null && !Objects.equals(user.getLastName(), source.lastName())) {
            user.setLastName(source.lastName());
            changed = true;
        }
        if (user.isLocked() == source.enabled()) {
            user.setLocked(!source.enabled());
            changed = true;
        }
        if (!user.getRoles().equals(source.roles())) {
            user.getRoles().clear();
            user.getRoles().addAll(source.roles());
            changed = true;
        }
        return changed;
    }
}
