package com.bricklayers.userservice.service;

import com.bricklayers.userservice.exception.UserNotFoundException;
import com.bricklayers.userservice.messaging.UserEventType;
import com.bricklayers.userservice.model.User;
import com.bricklayers.userservice.repository.UserRepository;
import com.bricklayers.userservice.security.KeycloakJwt;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserSyncService
  @version  1.0.0
  @since 12.12.2026
*/
@Service
@RequiredArgsConstructor
public class UserSyncService {

    private final UserRepository userRepository;
    private final OutboxService outboxService;

    @Transactional
    public User syncFromToken(Jwt jwt) {
        UUID id = KeycloakJwt.userId(jwt);
        Instant now = Instant.now();
        if (userRepository.touchLastSeen(id, now) > 0) {
            return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        }
        return createFromToken(jwt, id, now);
    }

    private User createFromToken(Jwt jwt, UUID id, Instant now) {
        String email = jwt.getClaimAsString("email");
        if (email == null) {
            throw new IllegalStateException("Token of user " + id + " has no email claim");
        }
        User user = User.builder()
                .id(id)
                .email(email.toLowerCase(Locale.ROOT))
                .firstName(jwt.getClaimAsString("given_name"))
                .lastName(jwt.getClaimAsString("family_name"))
                .roles(new HashSet<>(KeycloakJwt.applicationRoles(jwt)))
                .lastSeenAt(now)
                .build();
        User saved = userRepository.save(user);
        outboxService.saveUserEvent(UserEventType.USER_REGISTERED, saved);
        return saved;
    }
}
