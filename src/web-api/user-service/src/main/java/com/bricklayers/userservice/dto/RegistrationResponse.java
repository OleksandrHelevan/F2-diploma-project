package com.bricklayers.userservice.dto;

import com.bricklayers.userservice.model.RegistrationStatus;

import java.time.Instant;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  RegistrationResponse
  @version  1.0.0
  @since 12.12.2026
*/
public record RegistrationResponse(
        UUID registrationId,
        String email,
        RegistrationStatus status,
        UUID userId,
        String failureReason,
        Instant createdAt,
        Instant updatedAt
) {
}
