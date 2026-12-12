package com.bricklayers.userservice.dto;

import com.bricklayers.userservice.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  CreateUserRequest
  @version  1.0.0
  @since 12.12.2026
*/


public record CreateUserRequest(
        @NotBlank @Size(max = 100) String username,
        @NotBlank @Email @Size(max = 255) String email,
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        @Size(max = 32) @Pattern(regexp = "^\\+?[0-9 ()-]{7,32}$") String phoneNumber,
        @NotEmpty Set<@NotNull Role> roles
) {
}
