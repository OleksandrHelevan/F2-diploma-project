package com.bricklayers.userservice.dto;

import com.bricklayers.userservice.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  RegisterUserRequest
  @version  1.0.0
  @since 12.12.2026
*/
public record RegisterUserRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 8, max = 128) String password,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @Size(max = 32) @Pattern(regexp = "^\\+?[0-9 ()-]{7,32}$", message = "{validation.phone}") String phoneNumber,
        @NotNull Role role
) {
}
