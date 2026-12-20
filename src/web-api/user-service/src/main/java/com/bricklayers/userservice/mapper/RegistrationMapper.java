package com.bricklayers.userservice.mapper;

import com.bricklayers.userservice.dto.RegisterUserRequest;
import com.bricklayers.userservice.dto.RegistrationResponse;
import com.bricklayers.userservice.model.Registration;
import com.bricklayers.userservice.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  RegistrationMapper
  @version  1.0.0
  @since 12.12.2026
*/
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RegistrationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "keycloakUserId", ignore = true)
    @Mapping(target = "failureReason", ignore = true)
    @Mapping(target = "attempts", ignore = true)
    @Mapping(target = "nextAttemptAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Registration toRegistration(RegisterUserRequest request);

    @Mapping(target = "registrationId", source = "id")
    @Mapping(target = "userId", source = "keycloakUserId")
    RegistrationResponse toResponse(Registration registration);

    @Mapping(target = "id", source = "keycloakUserId")
    @Mapping(target = "roles", expression = "java(new java.util.HashSet<>(java.util.Set.of(registration.getRole())))")
    @Mapping(target = "locked", constant = "false")
    @Mapping(target = "lastSeenAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toUser(Registration registration);
}
