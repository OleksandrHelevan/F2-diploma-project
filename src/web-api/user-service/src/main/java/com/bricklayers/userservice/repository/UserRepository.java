package com.bricklayers.userservice.repository;

import com.bricklayers.userservice.model.Role;
import com.bricklayers.userservice.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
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
public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("select u from User u where :role member of u.roles")
    Page<User> findAllByRole(@Param("role") Role role, Pageable pageable);

    Page<User> findAllByLocked(boolean locked, Pageable pageable);

    long countByLocked(boolean locked);

    long countByLastSeenAtIsNull();

    long countByLastSeenAtAfter(Instant since);

    @Query("select r as role, count(u) as total from User u join u.roles r group by r")
    List<RoleCount> countByRole();

    interface RoleCount {

        Role getRole();

        long getTotal();
    }

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update User u set u.lastSeenAt = :seenAt where u.id = :id")
    int touchLastSeen(@Param("id") UUID id, @Param("seenAt") Instant seenAt);
}
