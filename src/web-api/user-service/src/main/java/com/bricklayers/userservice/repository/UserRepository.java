package com.bricklayers.userservice.repository;

import com.bricklayers.userservice.model.Role;
import com.bricklayers.userservice.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserRepository
  @version  1.0.0
  @since 12.12.2026
*/
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    /** Users that have the given role among their roles. */
    @Query("select u from User u where :role member of u.roles")
    Page<User> findAllByRole(@Param("role") Role role, Pageable pageable);

    Page<User> findAllByEnabled(boolean enabled, Pageable pageable);
}
