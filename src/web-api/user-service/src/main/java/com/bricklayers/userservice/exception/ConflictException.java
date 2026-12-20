package com.bricklayers.userservice.exception;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  ConflictException
  @version  1.0.0
  @since 12.12.2026
*/
public class ConflictException extends BusinessException {

    public ConflictException(String messageKey, Object... args) {
        super(ErrorCode.CONFLICT, messageKey, args, messageKey);
    }
}
