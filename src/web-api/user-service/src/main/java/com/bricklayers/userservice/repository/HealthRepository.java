package com.bricklayers.userservice.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  HealthRepository
  @version  1.0.0
  @since 12.12.2026
*/
@Repository
@RequiredArgsConstructor
public class HealthRepository {

    private final JdbcTemplate jdbcTemplate;

    public boolean isDatabaseAvailable() {
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return result != null && result == 1;
        } catch (DataAccessException e) {
            return false;
        }
    }
}
