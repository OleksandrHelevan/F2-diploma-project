package com.bricklayers.userservice.service;

import com.bricklayers.userservice.dto.RegisterUserRequest;
import com.bricklayers.userservice.dto.RegistrationResponse;

import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  RegistrationService
  @version  1.0.0
  @since 12.12.2026
*/
public interface RegistrationService {

    RegistrationResponse register(RegisterUserRequest request);

    RegistrationResponse createByAdmin(RegisterUserRequest request);

    RegistrationResponse getRegistration(UUID registrationId);
}
