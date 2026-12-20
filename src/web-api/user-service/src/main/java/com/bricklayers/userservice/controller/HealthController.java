package com.bricklayers.userservice.controller;

import com.bricklayers.userservice.dto.HealthResponse;
import com.bricklayers.userservice.service.HealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  HealthController
  @version  1.0.0
  @since 12.12.2026
*/
@Tag(name = "Health")
@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;

    @Operation(summary = "Service health", description = "Public. 200 if the database and Keycloak are reachable, 503 otherwise.")
    @SecurityRequirements
    @GetMapping
    public ResponseEntity<HealthResponse> health() {
        HealthResponse health = healthService.check();
        return ResponseEntity.status(health.status() == HealthResponse.HealthStatus.UP ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE).body(health);
    }
}
