package com.bricklayers.userservice.service;

import com.bricklayers.userservice.messaging.UserEventType;
import com.bricklayers.userservice.model.User;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  OutboxService
  @version  1.0.0
  @since 12.12.2026
*/
public interface OutboxService {

    void saveUserEvent(UserEventType eventType, User user);
}
