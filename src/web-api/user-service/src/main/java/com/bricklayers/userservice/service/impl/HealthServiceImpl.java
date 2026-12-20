package com.bricklayers.userservice.service.impl;

import com.bricklayers.userservice.dto.HealthResponse;
import com.bricklayers.userservice.dto.HealthResponse.HealthStatus;
import com.bricklayers.userservice.keycloak.KeycloakAdminClient;
import com.bricklayers.userservice.repository.HealthRepository;
import com.bricklayers.userservice.service.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  HealthServiceImpl
  @version  1.0.0
  @since 12.12.2026
*/
@Service
@RequiredArgsConstructor
public class HealthServiceImpl implements HealthService {

    private final HealthRepository healthRepository;
    private final KeycloakAdminClient keycloak;

    @Override
    public HealthResponse check() {
        HealthStatus database = toStatus(healthRepository.isDatabaseAvailable());
        HealthStatus keycloakStatus = toStatus(keycloak.isAvailable());
        HealthStatus overall = database == HealthStatus.UP && keycloakStatus == HealthStatus.UP
                ? HealthStatus.UP
                : HealthStatus.DOWN;
        return new HealthResponse(overall, database, keycloakStatus, Instant.now());
    }

    private static HealthStatus toStatus(boolean available) {
        return available ? HealthStatus.UP : HealthStatus.DOWN;
    }
}
