package com.bricklayers.userservice.service;

import com.bricklayers.userservice.dto.ProfileReplaceRequest;
import com.bricklayers.userservice.dto.UpdateUserRequest;
import com.bricklayers.userservice.dto.UserPatchRequest;
import com.bricklayers.userservice.dto.UserReplaceRequest;
import com.bricklayers.userservice.dto.UserResponse;
import com.bricklayers.userservice.dto.UserSearchCriteria;
import com.bricklayers.userservice.dto.UserStatsResponse;
import com.bricklayers.userservice.model.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Set;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserService
  @version  1.0.0
  @since 12.12.2026
*/
public interface UserService {

    UserResponse getCurrent(Jwt jwt);

    UserResponse getById(UUID id);

    Page<UserResponse> getUsers(UserSearchCriteria criteria, Pageable pageable);

    UserStatsResponse getStats();

    UserResponse updateProfile(UUID id, UpdateUserRequest request);

    UserResponse replaceProfile(UUID id, ProfileReplaceRequest request);

    UserResponse patch(UUID id, UserPatchRequest request);

    UserResponse replace(UUID id, UserReplaceRequest request);

    UserResponse changeRoles(UUID id, Set<Role> roles);

    UserResponse lock(UUID id, UUID currentUserId);

    UserResponse unlock(UUID id);

    void delete(UUID id, UUID currentUserId);
}
