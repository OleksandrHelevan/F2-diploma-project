package com.bricklayers.userservice.keycloak;

import org.springframework.boot.context.properties.ConfigurationProperties;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KeycloakProperties
  @version  1.0.0
  @since 12.12.2026
*/
@ConfigurationProperties(prefix = "keycloak")
public record KeycloakProperties(String serverUrl, String realm, String clientId, String clientSecret) {
}
