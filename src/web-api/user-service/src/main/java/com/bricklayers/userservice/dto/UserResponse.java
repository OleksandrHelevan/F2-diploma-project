package com.bricklayers.userservice.dto;

import com.bricklayers.userservice.model.Role;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserResponse
  @version  1.0.0
  @since 12.12.2026
*/
public record UserResponse(
        UUID id,
        String username,
        String email,
        String firstName,
        String lastName,
        String phoneNumber,
        Set<Role> roles,
        boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {
}
