package com.bricklayers.userservice.keycloak;

import com.bricklayers.userservice.model.Role;

import java.util.Set;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KeycloakUser
  @version  1.0.0
  @since 12.12.2026
*/
public record KeycloakUser(
        UUID id,
        String email,
        String firstName,
        String lastName,
        boolean enabled,
        Set<Role> roles
) {
}
