package com.bricklayers.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserPatchRequest
  @version  1.0.0
  @since 12.12.2026
*/
public record UserPatchRequest(
        @Email @Size(min = 3, max = 255) String email,
        @Size(min = 1, max = 100) @Pattern(regexp = ".*\\S.*", message = "{validation.not-blank}") String firstName,
        @Size(min = 1, max = 100) @Pattern(regexp = ".*\\S.*", message = "{validation.not-blank}") String lastName,
        @Size(max = 32) @Pattern(regexp = "^\\+?[0-9 ()-]{7,32}$", message = "{validation.phone}") String phoneNumber
) {
}
