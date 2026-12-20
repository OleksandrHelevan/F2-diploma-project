package com.bricklayers.userservice.controller;

import com.bricklayers.userservice.dto.ChangeRolesRequest;
import com.bricklayers.userservice.dto.ProfileReplaceRequest;
import com.bricklayers.userservice.dto.RegisterUserRequest;
import com.bricklayers.userservice.dto.RegistrationResponse;
import com.bricklayers.userservice.dto.UpdateUserRequest;
import com.bricklayers.userservice.dto.UserPatchRequest;
import com.bricklayers.userservice.dto.UserReplaceRequest;
import com.bricklayers.userservice.dto.UserResponse;
import com.bricklayers.userservice.dto.UserSearchCriteria;
import com.bricklayers.userservice.dto.UserStatsResponse;
import com.bricklayers.userservice.model.Role;
import com.bricklayers.userservice.security.KeycloakJwt;
import com.bricklayers.userservice.service.RegistrationService;
import com.bricklayers.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  UserController
  @version  1.0.0
  @since 12.12.2026
*/
@Tag(name = "Users", description = "Profiles; login data is managed in Keycloak")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private static final String REGISTRATIONS_PATH = "/api/v1/users/registrations/";

    private final UserService userService;
    private final RegistrationService registrationService;

    @Operation(summary = "Register", description = "Public. Starts the registration and returns its id; "
            + "follow the progress with GET /registrations/{id}. Role: BUILDER, FOREMAN, SUPPLIER or CUSTOMER.")
    @SecurityRequirements
    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody RegisterUserRequest request) {
        return accepted(registrationService.register(request));
    }

    @Operation(summary = "Create user", description = "Role: SUPERADMIN. Any role can be given. Runs the same saga "
            + "as registration; follow the progress with GET /registrations/{id}.")
    @PostMapping
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<RegistrationResponse> create(@Valid @RequestBody RegisterUserRequest request) {
        return accepted(registrationService.createByAdmin(request));
    }

    @Operation(summary = "Registration progress", description = "Public. PENDING -> ACCOUNT_CREATED -> ROLE_ASSIGNED -> "
            + "PROFILE_CREATED -> COMPLETED; on errors COMPENSATING -> FAILED.")
    @SecurityRequirements
    @GetMapping("/registrations/{registrationId}")
    public RegistrationResponse registration(@PathVariable UUID registrationId) {
        return registrationService.getRegistration(registrationId);
    }

    @Operation(summary = "My profile", description = "Any authenticated user. Updates lastSeenAt.")
    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return userService.getCurrent(jwt);
    }

    @Operation(summary = "Replace my profile", description = "Any authenticated user. firstName and lastName are required, "
            + "a missing phoneNumber is cleared; names are also changed in Keycloak.")
    @PutMapping("/me")
    public UserResponse replaceMe(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProfileReplaceRequest request) {
        return userService.replaceProfile(KeycloakJwt.userId(jwt), request);
    }

    @Operation(summary = "Update my profile", description = "Any authenticated user. Missing fields are left unchanged; "
            + "names are also changed in Keycloak.")
    @PatchMapping("/me")
    public UserResponse updateMe(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UpdateUserRequest request) {
        return userService.updateProfile(KeycloakJwt.userId(jwt), request);
    }

    @Operation(summary = "Users page", description = "Role: SUPERADMIN. Filters are optional; search matches email, "
            + "first and last name. page starts at 0, size is at most 100, sort e.g. email,asc.")
    @GetMapping
    @PreAuthorize("hasRole('SUPERADMIN')")
    public PagedModel<UserResponse> getUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean locked,
            @Parameter(description = "true: never signed in, false: signed in at least once") @RequestParam(required = false) Boolean neverSeen,
            @Parameter(description = "Part of email or name") @RequestParam(required = false) @Size(max = 100) String search,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(userService.getUsers(new UserSearchCriteria(role, locked, neverSeen, search), pageable));
    }

    @Operation(summary = "Users summary", description = "Role: SUPERADMIN. Totals by status and role, users seen in "
            + "the last 24 hours and registrations that are still running.")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public UserStatsResponse getStats() {
        return userService.getStats();
    }

    @Operation(summary = "Profile by id", description = "Any authenticated user.")
    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable UUID id) {
        return userService.getById(id);
    }

    @Operation(summary = "Replace user", description = "Role: SUPERADMIN. email, firstName and lastName are required, "
            + "a missing phoneNumber is cleared; email and names are also changed in Keycloak.")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public UserResponse replace(@PathVariable UUID id, @Valid @RequestBody UserReplaceRequest request) {
        return userService.replace(id, request);
    }

    @Operation(summary = "Update user", description = "Role: SUPERADMIN. Missing fields are left unchanged; "
            + "email and names are also changed in Keycloak.")
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public UserResponse patch(@PathVariable UUID id, @Valid @RequestBody UserPatchRequest request) {
        return userService.patch(id, request);
    }

    @Operation(summary = "Replace roles", description = "Role: SUPERADMIN. Takes effect in the user's token after it is refreshed.")
    @PutMapping("/{id}/roles")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public UserResponse changeRoles(@PathVariable UUID id, @Valid @RequestBody ChangeRolesRequest request) {
        return userService.changeRoles(id, request.roles());
    }

    @Operation(summary = "Lock user", description = "Role: SUPERADMIN. Disables the Keycloak account and ends its sessions.")
    @PostMapping("/{id}/lock")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public UserResponse lock(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return userService.lock(id, KeycloakJwt.userId(jwt));
    }

    @Operation(summary = "Unlock user", description = "Role: SUPERADMIN.")
    @PostMapping("/{id}/unlock")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public UserResponse unlock(@PathVariable UUID id) {
        return userService.unlock(id);
    }

    @Operation(summary = "Delete user", description = "Role: SUPERADMIN. Deletes the Keycloak account and the profile.")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        userService.delete(id, KeycloakJwt.userId(jwt));
    }

    private static ResponseEntity<RegistrationResponse> accepted(RegistrationResponse registration) {
        return ResponseEntity.accepted()
                .location(URI.create(REGISTRATIONS_PATH + registration.registrationId()))
                .body(registration);
    }
}
