package com.bricklayers.userservice.repository;

import com.bricklayers.userservice.model.Registration;
import com.bricklayers.userservice.model.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  RegistrationRepository
  @version  1.0.0
  @since 12.12.2026
*/
@Repository
public interface RegistrationRepository extends JpaRepository<Registration, UUID> {

    long countByStatusIn(Collection<RegistrationStatus> statuses);

    boolean existsByEmailAndStatusIn(String email, Collection<RegistrationStatus> statuses);

    boolean existsByKeycloakUserIdAndStatusIn(UUID keycloakUserId, Collection<RegistrationStatus> statuses);

    @Query(value = """
            SELECT id FROM registrations
            WHERE status NOT IN ('COMPLETED', 'FAILED') AND next_attempt_at <= now()
            ORDER BY next_attempt_at
            LIMIT :limit
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<UUID> lockDue(@Param("limit") int limit);

    @Modifying
    @Query("update Registration r set r.nextAttemptAt = :until where r.id in :ids")
    void lease(@Param("ids") Collection<UUID> ids, @Param("until") Instant until);
}
