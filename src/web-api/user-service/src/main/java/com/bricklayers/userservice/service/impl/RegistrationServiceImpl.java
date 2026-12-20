package com.bricklayers.userservice.service.impl;

import com.bricklayers.userservice.dto.RegisterUserRequest;
import com.bricklayers.userservice.dto.RegistrationResponse;
import com.bricklayers.userservice.exception.EmailAlreadyUsedException;
import com.bricklayers.userservice.exception.InvalidRequestException;
import com.bricklayers.userservice.exception.KeycloakException;
import com.bricklayers.userservice.exception.RegistrationNotFoundException;
import com.bricklayers.userservice.i18n.I18nMessage;
import com.bricklayers.userservice.keycloak.KeycloakAdminClient;
import com.bricklayers.userservice.mapper.RegistrationMapper;
import com.bricklayers.userservice.model.Registration;
import com.bricklayers.userservice.model.RegistrationStatus;
import com.bricklayers.userservice.model.Role;
import com.bricklayers.userservice.repository.RegistrationRepository;
import com.bricklayers.userservice.repository.UserRepository;
import com.bricklayers.userservice.service.MessageService;
import com.bricklayers.userservice.service.RegistrationService;
import com.bricklayers.userservice.service.saga.RegistrationSaga;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  RegistrationServiceImpl
  @version  1.0.0
  @since 12.12.2026
*/
@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrationServiceImpl implements RegistrationService {

    private static final Set<Role> SELF_REGISTRATION_ROLES =
            EnumSet.of(Role.BUILDER, Role.FOREMAN, Role.SUPPLIER, Role.CUSTOMER);

    private final RegistrationRepository registrationRepository;
    private final UserRepository userRepository;
    private final KeycloakAdminClient keycloak;
    private final RegistrationMapper registrationMapper;
    private final RegistrationSaga registrationSaga;
    private final TransactionTemplate transactionTemplate;
    private final MessageService messages;

    @Override
    public RegistrationResponse register(RegisterUserRequest request) {
        if (!SELF_REGISTRATION_ROLES.contains(request.role())) {
            throw new InvalidRequestException("error.registration.role-not-allowed", request.role());
        }
        return start(request);
    }

    @Override
    public RegistrationResponse createByAdmin(RegisterUserRequest request) {
        return start(request);
    }

    @Override
    public RegistrationResponse getRegistration(UUID registrationId) {
        return registrationRepository.findById(registrationId)
                .map(this::toResponse)
                .orElseThrow(() -> new RegistrationNotFoundException(registrationId));
    }

    private RegistrationResponse start(RegisterUserRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)
                || registrationRepository.existsByEmailAndStatusIn(email, RegistrationStatus.ACTIVE)) {
            throw new EmailAlreadyUsedException(email);
        }

        Registration registration = registrationMapper.toRegistration(request);
        registration.setId(UUID.randomUUID());
        registration.setEmail(email);
        registration.setStatus(RegistrationStatus.PENDING);
        registration.setNextAttemptAt(Instant.now().plus(RegistrationSaga.IN_FLIGHT_TIMEOUT));
        try {
            transactionTemplate.executeWithoutResult(status -> registrationRepository.saveAndFlush(registration));
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyUsedException(email);
        }

        UUID keycloakUserId;
        try {
            keycloakUserId = keycloak.createUser(email, request.firstName(), request.lastName(), request.password(), false);
        } catch (EmailAlreadyUsedException | InvalidRequestException e) {
            registrationSaga.reject(registration.getId(), e.toI18nMessage());
            throw e;
        } catch (KeycloakException e) {
            log.warn("Keycloak did not confirm the account of registration {}, it will be checked later",
                    registration.getId(), e);
            return current(registration);
        }

        try {
            registrationSaga.accountCreated(registration.getId(), keycloakUserId);
            registrationSaga.advance(registration.getId());
        } catch (RuntimeException e) {
            log.warn("Registration {} will be finished in the background", registration.getId(), e);
        }
        return current(registration);
    }

    private RegistrationResponse current(Registration registration) {
        try {
            return getRegistration(registration.getId());
        } catch (RuntimeException e) {
            return toResponse(registration);
        }
    }

    private RegistrationResponse toResponse(Registration registration) {
        RegistrationResponse response = registrationMapper.toResponse(registration);
        return new RegistrationResponse(response.registrationId(), response.email(), response.status(),
                response.userId(), localizeFailure(I18nMessage.decode(registration.getFailureReason())),
                response.createdAt(), response.updatedAt());
    }

    private String localizeFailure(I18nMessage reason) {
        if (reason == null) {
            return null;
        }
        if (RegistrationSaga.ROLLED_BACK.equals(reason.key())) {
            I18nMessage cause = reason.cause();
            return messages.get(RegistrationSaga.ROLLED_BACK,
                    localizeFailure(cause == null ? I18nMessage.of(RegistrationSaga.UNKNOWN_REASON) : cause));
        }
        return messages.get(reason);
    }
}
