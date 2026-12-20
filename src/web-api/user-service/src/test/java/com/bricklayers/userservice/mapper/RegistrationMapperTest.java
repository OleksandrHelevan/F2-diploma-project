package com.bricklayers.userservice.mapper;

import com.bricklayers.userservice.dto.RegisterUserRequest;
import com.bricklayers.userservice.model.Registration;
import com.bricklayers.userservice.model.Role;
import com.bricklayers.userservice.model.User;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationMapperTest {

    private final RegistrationMapper mapper = Mappers.getMapper(RegistrationMapper.class);

    @Test
    void toRegistration_doesNotKeepThePassword() {
        var request = new RegisterUserRequest("jdoe@mail.com", "secret-password", "John", "Doe",
                "+380501234567", Role.BUILDER);

        Registration registration = mapper.toRegistration(request);

        assertThat(registration.getEmail()).isEqualTo("jdoe@mail.com");
        assertThat(registration.getRole()).isEqualTo(Role.BUILDER);
        assertThat(registration).hasNoNullFieldsOrPropertiesExcept(
                "id", "status", "keycloakUserId", "failureReason", "nextAttemptAt", "version", "createdAt", "updatedAt");
        assertThat(registration.toString()).doesNotContain("secret-password");
    }

    @Test
    void toUser_usesTheKeycloakIdAndAMutableRoleSet() {
        UUID keycloakUserId = UUID.randomUUID();
        Registration registration = Registration.builder()
                .id(UUID.randomUUID()).keycloakUserId(keycloakUserId)
                .email("jdoe@mail.com").firstName("John").lastName("Doe").phoneNumber("+380501234567")
                .role(Role.FOREMAN)
                .build();

        User user = mapper.toUser(registration);
        user.getRoles().add(Role.BUILDER);

        assertThat(user.getId()).isEqualTo(keycloakUserId);
        assertThat(user.getRoles()).containsExactlyInAnyOrder(Role.FOREMAN, Role.BUILDER);
        assertThat(user.isLocked()).isFalse();
    }
}
