package com.bricklayers.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  ProfileReplaceRequest
  @version  1.0.0
  @since 12.12.2026
*/
public record ProfileReplaceRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @Size(max = 32) @Pattern(regexp = "^\\+?[0-9 ()-]{7,32}$", message = "{validation.phone}") String phoneNumber
) {
}
