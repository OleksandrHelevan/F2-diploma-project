package com.bricklayers.userservice.exception;

import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  RegistrationNotFoundException
  @version  1.0.0
  @since 12.12.2026
*/
public class RegistrationNotFoundException extends BusinessException {

    public RegistrationNotFoundException(UUID id) {
        super(ErrorCode.REGISTRATION_NOT_FOUND, "error.registration.not-found", new Object[]{id},
                "Registration " + id + " not found");
    }
}
