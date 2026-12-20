package com.bricklayers.userservice.model;

import java.util.EnumSet;
import java.util.Set;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  RegistrationStatus
  @version  1.0.0
  @since 12.12.2026
*/
public enum RegistrationStatus {
    PENDING,
    ACCOUNT_CREATED,
    ROLE_ASSIGNED,
    PROFILE_CREATED,
    COMPLETED,
    COMPENSATING,
    FAILED;

    public static final Set<RegistrationStatus> ACTIVE =
            EnumSet.of(PENDING, ACCOUNT_CREATED, ROLE_ASSIGNED, PROFILE_CREATED, COMPENSATING);

    public boolean isTerminal() {
        return this == COMPLETED || this == FAILED;
    }
}
