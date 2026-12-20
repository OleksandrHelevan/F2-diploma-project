package com.bricklayers.userservice.dto;

import com.bricklayers.userservice.model.Role;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  ChangeRolesRequest
  @version  1.0.0
  @since 12.12.2026
*/
public record ChangeRolesRequest(@NotEmpty Set<@NotNull Role> roles) {
}
