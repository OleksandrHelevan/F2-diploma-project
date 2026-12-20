package com.bricklayers.userservice.exception;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KeycloakException
  @version  1.0.0
  @since 12.12.2026
*/
public class KeycloakException extends BusinessException {

    public KeycloakException(String message) {
        this(message, null);
    }

    public KeycloakException(String message, Throwable cause) {
        super(ErrorCode.IDENTITY_PROVIDER_UNAVAILABLE, ErrorCode.IDENTITY_PROVIDER_UNAVAILABLE.detailKey(), null,
                message, cause);
    }
}
