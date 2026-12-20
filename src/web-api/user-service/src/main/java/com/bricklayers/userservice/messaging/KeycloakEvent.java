package com.bricklayers.userservice.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KeycloakEvent
  @version  1.0.0
  @since 12.12.2026
*/
@JsonIgnoreProperties(ignoreUnknown = true)
public record KeycloakEvent(
        String id,
        String kind,
        String type,
        String resourceType,
        String resourcePath,
        String realm,
        String userId,
        Long time
) {
}
