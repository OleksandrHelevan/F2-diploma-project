package com.bricklayers.userservice.messaging;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserEventType
  @version  1.0.0
  @since 12.12.2026
*/
public enum UserEventType {
    USER_REGISTERED,
    USER_UPDATED,
    USER_ROLES_CHANGED,
    USER_LOCKED,
    USER_UNLOCKED,
    USER_DELETED
}
