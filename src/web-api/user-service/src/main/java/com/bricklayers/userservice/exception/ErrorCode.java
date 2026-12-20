package com.bricklayers.userservice.exception;

import org.springframework.http.HttpStatus;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  ErrorCode
  @version  1.0.0
  @since 12.12.2026
*/
public enum ErrorCode {
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Validation failed"),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "Invalid request"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Unauthorized"),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "Access denied"),
    USER_LOCKED(HttpStatus.FORBIDDEN, "User is locked"),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "User not found"),
    REGISTRATION_NOT_FOUND(HttpStatus.NOT_FOUND, "Registration not found"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "Resource not found"),
    EMAIL_ALREADY_USED(HttpStatus.CONFLICT, "Email already used"),
    CONFLICT(HttpStatus.CONFLICT, "Conflict"),
    IDENTITY_PROVIDER_UNAVAILABLE(HttpStatus.BAD_GATEWAY, "Identity provider unavailable"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error");

    private final HttpStatus status;
    private final String title;

    ErrorCode(HttpStatus status, String title) {
        this.status = status;
        this.title = title;
    }

    public HttpStatus status() {
        return status;
    }

    public String title() {
        return title;
    }

    public String slug() {
        return name().toLowerCase().replace('_', '-');
    }

    public String titleKey() {
        return "error.title." + slug();
    }

    public String detailKey() {
        return "error.detail." + slug();
    }

    public static ErrorCode fromStatus(int status) {
        return switch (status) {
            case 400 -> INVALID_REQUEST;
            case 401 -> UNAUTHORIZED;
            case 403 -> ACCESS_DENIED;
            case 404 -> RESOURCE_NOT_FOUND;
            case 409 -> CONFLICT;
            case 502, 503, 504 -> IDENTITY_PROVIDER_UNAVAILABLE;
            default -> status >= 500 ? INTERNAL_ERROR : INVALID_REQUEST;
        };
    }
}
