package com.bricklayers.userservice.exception;

import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserNotFoundException
  @version  1.0.0
  @since 12.12.2026
*/
public class UserNotFoundException extends BusinessException {

    public UserNotFoundException(UUID id) {
        super(ErrorCode.USER_NOT_FOUND, "error.user.not-found", new Object[]{id}, "User " + id + " not found");
    }
}
