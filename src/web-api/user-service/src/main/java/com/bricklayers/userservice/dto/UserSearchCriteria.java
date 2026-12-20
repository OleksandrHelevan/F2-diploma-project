package com.bricklayers.userservice.dto;

import com.bricklayers.userservice.model.Role;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserSearchCriteria
  @version  1.0.0
  @since 12.12.2026
*/
public record UserSearchCriteria(
        Role role,
        Boolean locked,
        Boolean neverSeen,
        String query
) {
}
