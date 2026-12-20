package com.bricklayers.userservice.messaging;

import com.bricklayers.userservice.dto.UserResponse;

import java.time.Instant;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserEvent
  @version  1.0.0
  @since 12.12.2026
*/
public record UserEvent(
        UUID eventId,
        UserEventType eventType,
        int version,
        Instant occurredAt,
        UUID userId,
        UserResponse user
) {

    public static final int CURRENT_VERSION = 1;
}
