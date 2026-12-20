package com.bricklayers.userservice.dto;

import java.time.Instant;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  HealthResponse
  @version  1.0.0
  @since 12.12.2026
*/
public record HealthResponse(
        HealthStatus status,
        HealthStatus database,
        HealthStatus keycloak,
        Instant checkedAt
) {

    public enum HealthStatus {
        UP, DOWN
    }
}
