package com.bricklayers.userservice.service;

import com.bricklayers.userservice.dto.HealthResponse;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  HealthService
  @version  1.0.0
  @since 12.12.2026
*/
public interface HealthService {

    HealthResponse check();
}
