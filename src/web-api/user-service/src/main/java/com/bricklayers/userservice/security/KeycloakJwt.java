package com.bricklayers.userservice.security;

import com.bricklayers.userservice.model.Role;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KeycloakJwt
  @version  1.0.0
  @since 12.12.2026
*/
public final class KeycloakJwt {

    private static final Set<String> KNOWN_ROLES =
            Arrays.stream(Role.values()).map(Enum::name).collect(Collectors.toUnmodifiableSet());

    private KeycloakJwt() {
    }

    public static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    public static Set<String> realmRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
            return Set.of();
        }
        return roles.stream().map(String::valueOf).collect(Collectors.toUnmodifiableSet());
    }

    public static Set<Role> applicationRoles(Jwt jwt) {
        Set<Role> roles = EnumSet.noneOf(Role.class);
        realmRoles(jwt).stream().filter(KNOWN_ROLES::contains).map(Role::valueOf).forEach(roles::add);
        return roles;
    }
}
