package com.bricklayers.userservice.security;

import com.bricklayers.userservice.model.User;
import com.bricklayers.userservice.service.UserSyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserActivityTracker
  @version  1.0.0
  @since 12.12.2026
*/
@Slf4j
@Component
public class UserActivityTracker {

    private final UserSyncService userSyncService;
    private final Duration syncInterval;
    private final Map<UUID, State> states = new ConcurrentHashMap<>();

    public UserActivityTracker(UserSyncService userSyncService,
                               @Value("${user-service.activity.sync-interval:PT1M}") Duration syncInterval) {
        this.userSyncService = userSyncService;
        this.syncInterval = syncInterval;
    }

    public boolean onAuthenticatedRequest(Jwt jwt) {
        UUID id = KeycloakJwt.userId(jwt);
        Instant now = Instant.now();
        State state = states.get(id);
        if (state == null || state.syncedAt().plus(syncInterval).isBefore(now)) {
            try {
                User user = userSyncService.syncFromToken(jwt);
                state = new State(now, user.isLocked());
                states.put(id, state);
            } catch (RuntimeException e) {
                log.warn("Could not sync user {} from the access token", id, e);
            }
        }
        return state == null || !state.locked();
    }

    public void forget(UUID userId) {
        states.remove(userId);
    }

    private record State(Instant syncedAt, boolean locked) {
    }
}
