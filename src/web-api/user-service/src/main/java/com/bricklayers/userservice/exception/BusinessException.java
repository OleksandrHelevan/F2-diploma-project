package com.bricklayers.userservice.exception;

import com.bricklayers.userservice.i18n.I18nMessage;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  BusinessException
  @version  1.0.0
  @since 12.12.2026
*/
public abstract class BusinessException extends RuntimeException {

    private static final Object[] NO_ARGS = new Object[0];

    private final ErrorCode errorCode;
    private final String messageKey;
    private final Object[] messageArgs;

    protected BusinessException(ErrorCode errorCode, String messageKey, Object[] messageArgs, String message,
                                Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.messageKey = messageKey;
        this.messageArgs = messageArgs == null ? NO_ARGS : messageArgs.clone();
    }

    protected BusinessException(ErrorCode errorCode, String messageKey, Object[] messageArgs, String message) {
        this(errorCode, messageKey, messageArgs, message, null);
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public Object[] getMessageArgs() {
        return messageArgs.clone();
    }

    public I18nMessage toI18nMessage() {
        return I18nMessage.of(messageKey, messageArgs);
    }
}
