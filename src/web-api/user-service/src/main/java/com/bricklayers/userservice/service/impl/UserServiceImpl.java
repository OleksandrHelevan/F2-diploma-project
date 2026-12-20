package com.bricklayers.userservice.service.impl;

import com.bricklayers.userservice.dto.ProfileReplaceRequest;
import com.bricklayers.userservice.dto.UpdateUserRequest;
import com.bricklayers.userservice.dto.UserPatchRequest;
import com.bricklayers.userservice.dto.UserReplaceRequest;
import com.bricklayers.userservice.dto.UserResponse;
import com.bricklayers.userservice.dto.UserSearchCriteria;
import com.bricklayers.userservice.dto.UserStatsResponse;
import com.bricklayers.userservice.exception.ConflictException;
import com.bricklayers.userservice.exception.EmailAlreadyUsedException;
import com.bricklayers.userservice.exception.InvalidRequestException;
import com.bricklayers.userservice.exception.UserNotFoundException;
import com.bricklayers.userservice.keycloak.KeycloakAdminClient;
import com.bricklayers.userservice.mapper.UserMapper;
import com.bricklayers.userservice.messaging.UserEventType;
import com.bricklayers.userservice.model.RegistrationStatus;
import com.bricklayers.userservice.model.Role;
import com.bricklayers.userservice.model.User;
import com.bricklayers.userservice.repository.RegistrationRepository;
import com.bricklayers.userservice.repository.UserRepository;
import com.bricklayers.userservice.repository.UserSpecifications;
import com.bricklayers.userservice.security.KeycloakJwt;
import com.bricklayers.userservice.security.UserActivityTracker;
import com.bricklayers.userservice.service.OutboxService;
import com.bricklayers.userservice.service.UserService;
import com.bricklayers.userservice.service.UserSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserServiceImpl
  @version  1.0.0
  @since 12.12.2026
*/
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Duration RECENT_ACTIVITY = Duration.ofHours(24);

    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;
    private final KeycloakAdminClient keycloak;
    private final UserMapper userMapper;
    private final UserSyncService userSyncService;
    private final UserActivityTracker activityTracker;
    private final OutboxService outboxService;

    @Override
    public UserResponse getCurrent(Jwt jwt) {
        User user = userRepository.findById(KeycloakJwt.userId(jwt))
                .orElseGet(() -> userSyncService.syncFromToken(jwt));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(UUID id) {
        return userMapper.toResponse(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getUsers(UserSearchCriteria criteria, Pageable pageable) {
        return userRepository.findAll(UserSpecifications.matching(criteria), pageable)
                .map(userMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserStatsResponse getStats() {
        Map<Role, Long> byRole = new EnumMap<>(Role.class);
        for (Role role : Role.values()) {
            byRole.put(role, 0L);
        }
        userRepository.countByRole().forEach(count -> byRole.put(count.getRole(), count.getTotal()));
        long locked = userRepository.countByLocked(true);
        long total = userRepository.count();
        return new UserStatsResponse(
                total,
                total - locked,
                locked,
                userRepository.countByLastSeenAtIsNull(),
                userRepository.countByLastSeenAtAfter(Instant.now().minus(RECENT_ACTIVITY)),
                registrationRepository.countByStatusIn(RegistrationStatus.ACTIVE),
                byRole);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(UUID id, UpdateUserRequest request) {
        User user = find(id);
        syncIdentity(user, null, request.firstName(), request.lastName());
        userMapper.updateEntity(request, user);
        return saveUpdated(user);
    }

    @Override
    @Transactional
    public UserResponse replaceProfile(UUID id, ProfileReplaceRequest request) {
        User user = find(id);
        syncIdentity(user, null, request.firstName(), request.lastName());
        userMapper.replaceProfile(request, user);
        return saveUpdated(user);
    }

    @Override
    @Transactional
    public UserResponse patch(UUID id, UserPatchRequest request) {
        User user = find(id);
        syncIdentity(user, request.email(), request.firstName(), request.lastName());
        userMapper.patchEntity(request, user);
        return saveUpdated(user);
    }

    @Override
    @Transactional
    public UserResponse replace(UUID id, UserReplaceRequest request) {
        User user = find(id);
        syncIdentity(user, request.email(), request.firstName(), request.lastName());
        userMapper.replaceEntity(request, user);
        return saveUpdated(user);
    }

    @Override
    @Transactional
    public UserResponse changeRoles(UUID id, Set<Role> roles) {
        User user = find(id);
        Set<Role> toAdd = EnumSet.noneOf(Role.class);
        toAdd.addAll(roles);
        toAdd.removeAll(user.getRoles());
        Set<Role> toRemove = EnumSet.noneOf(Role.class);
        toRemove.addAll(user.getRoles());
        toRemove.removeAll(roles);

        keycloak.addRealmRoles(id, toAdd);
        keycloak.removeRealmRoles(id, toRemove);
        user.setRoles(new HashSet<>(roles));
        User saved = userRepository.save(user);
        outboxService.saveUserEvent(UserEventType.USER_ROLES_CHANGED, saved);
        activityTracker.forget(id);
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public UserResponse lock(UUID id, UUID currentUserId) {
        if (id.equals(currentUserId)) {
            throw new InvalidRequestException("error.user.cannot-lock-self");
        }
        User user = find(id);
        if (user.isLocked()) {
            return userMapper.toResponse(user);
        }
        keycloak.setEnabled(id, false);
        keycloak.logout(id);
        user.setLocked(true);
        User saved = userRepository.save(user);
        outboxService.saveUserEvent(UserEventType.USER_LOCKED, saved);
        activityTracker.forget(id);
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public UserResponse unlock(UUID id) {
        User user = find(id);
        if (!user.isLocked()) {
            return userMapper.toResponse(user);
        }
        keycloak.setEnabled(id, true);
        user.setLocked(false);
        User saved = userRepository.save(user);
        outboxService.saveUserEvent(UserEventType.USER_UNLOCKED, saved);
        activityTracker.forget(id);
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID id, UUID currentUserId) {
        if (id.equals(currentUserId)) {
            throw new InvalidRequestException("error.user.cannot-delete-self");
        }
        User user = find(id);
        keycloak.deleteUser(id);
        outboxService.saveUserEvent(UserEventType.USER_DELETED, user);
        userRepository.delete(user);
        activityTracker.forget(id);
    }

    private void syncIdentity(User user, String email, String firstName, String lastName) {
        String newEmail = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
        boolean emailChanged = newEmail != null && !newEmail.equals(user.getEmail());
        boolean firstNameChanged = firstName != null && !Objects.equals(firstName, user.getFirstName());
        boolean lastNameChanged = lastName != null && !Objects.equals(lastName, user.getLastName());
        if (!emailChanged && !firstNameChanged && !lastNameChanged) {
            return;
        }
        if (emailChanged && userRepository.existsByEmail(newEmail)) {
            throw new EmailAlreadyUsedException(newEmail);
        }
        try {
            keycloak.updateUser(user.getId(), kcUser -> {
                if (emailChanged) {
                    kcUser.put("email", newEmail);
                    kcUser.put("username", newEmail);
                }
                if (firstNameChanged) {
                    kcUser.put("firstName", firstName);
                }
                if (lastNameChanged) {
                    kcUser.put("lastName", lastName);
                }
            });
        } catch (ConflictException e) {
            if (emailChanged) {
                throw new EmailAlreadyUsedException(newEmail);
            }
            throw e;
        }
        if (emailChanged) {
            user.setEmail(newEmail);
        }
    }

    private UserResponse saveUpdated(User user) {
        User saved = userRepository.saveAndFlush(user);
        outboxService.saveUserEvent(UserEventType.USER_UPDATED, saved);
        return userMapper.toResponse(saved);
    }

    private User find(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }
}
