package com.bricklayers.userservice.repository;

import com.bricklayers.userservice.model.CompanyMember;
import com.bricklayers.userservice.model.CompanyMemberRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  CompanyMemberRepository
  @version  1.0.0
  @since  20.12.2026
*/
@Repository
public interface CompanyMemberRepository extends JpaRepository<CompanyMember, UUID> {

    @EntityGraph(attributePaths = "user")
    Page<CompanyMember> findAllByCompanyId(UUID companyId, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Page<CompanyMember> findAllByCompanyIdAndRole(UUID companyId, CompanyMemberRole role, Pageable pageable);

    Optional<CompanyMember> findByCompanyIdAndUserId(UUID companyId, UUID userId);

    boolean existsByCompanyIdAndUserId(UUID companyId, UUID userId);

    @EntityGraph(attributePaths = "company")
    List<CompanyMember> findAllByUserId(UUID userId);

    long countByCompanyIdAndRole(UUID companyId, CompanyMemberRole role);
}
