package com.bricklayers.userservice.exception;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  EmailAlreadyUsedException
  @version  1.0.0
  @since 12.12.2026
*/
public class EmailAlreadyUsedException extends BusinessException {

    public EmailAlreadyUsedException(String email) {
        super(ErrorCode.EMAIL_ALREADY_USED, "error.email.already-used", new Object[]{email},
                "Email " + email + " is already used");
    }
}
