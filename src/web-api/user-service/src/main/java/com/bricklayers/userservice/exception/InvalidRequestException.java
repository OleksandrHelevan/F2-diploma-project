package com.bricklayers.userservice.exception;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  InvalidRequestException
  @version  1.0.0
  @since 12.12.2026
*/
public class InvalidRequestException extends BusinessException {

    public InvalidRequestException(String messageKey, Object... args) {
        super(ErrorCode.INVALID_REQUEST, messageKey, args, messageKey);
    }
}
