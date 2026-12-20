package com.bricklayers.userservice.repository;

import com.bricklayers.userservice.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  CompanyRepository
  @version  1.0.0
  @since  20.12.2026
*/
@Repository
public interface CompanyRepository extends JpaRepository<Company, UUID>, JpaSpecificationExecutor<Company> {

    Optional<Company> findByAdminId(UUID adminUserId);

    boolean existsByAdminId(UUID adminUserId);

    boolean existsByEmailIgnoreCase(String email);
}
