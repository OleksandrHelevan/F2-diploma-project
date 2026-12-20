package com.bricklayers.userservice.service;

import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KeycloakSyncService
  @version  1.0.0
  @since 12.12.2026
*/
public interface KeycloakSyncService {

    void reconcile(UUID userId);
}
