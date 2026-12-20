package com.bricklayers.userservice.dto;

import com.bricklayers.userservice.model.Role;

import java.util.Map;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserStatsResponse
  @version  1.0.0
  @since 20.12.2026
*/
public record UserStatsResponse(
        long total,
        long active,
        long locked,
        long neverSeen,
        long seenLast24Hours,
        long registrationsInProgress,
        Map<Role, Long> byRole
) {
}
