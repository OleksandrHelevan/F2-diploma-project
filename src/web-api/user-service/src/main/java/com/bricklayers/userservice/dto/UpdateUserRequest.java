package com.bricklayers.userservice.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UpdateUserRequest
  @version  1.0.0
  @since 12.12.2026
*/
public record UpdateUserRequest(
        @Size(min = 1, max = 100) @Pattern(regexp = ".*\\S.*", message = "{validation.not-blank}") String firstName,
        @Size(min = 1, max = 100) @Pattern(regexp = ".*\\S.*", message = "{validation.not-blank}") String lastName,
        @Size(max = 32) @Pattern(regexp = "^\\+?[0-9 ()-]{7,32}$", message = "{validation.phone}") String phoneNumber
) {
}
