package com.bricklayers.userservice.mapper;

import com.bricklayers.userservice.model.Role;
import com.bricklayers.userservice.model.User;
import com.bricklayers.userservice.dto.CreateUserRequest;
import com.bricklayers.userservice.dto.UpdateUserRequest;
import com.bricklayers.userservice.dto.UserResponse;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    void toEntity_takesIdFromKeycloakAndEnablesUser() {
        UUID keycloakId = UUID.randomUUID();
        var request = new CreateUserRequest("jdoe", "jdoe@mail.com", "John", "Doe", "+380501234567", Set.of(Role.BUILDER, Role.FOREMAN));

        User user = mapper.toEntity(request, keycloakId);

        assertThat(user.getId()).isEqualTo(keycloakId);
        assertThat(user.getUsername()).isEqualTo("jdoe");
        assertThat(user.getEmail()).isEqualTo("jdoe@mail.com");
        assertThat(user.getFirstName()).isEqualTo("John");
        assertThat(user.getLastName()).isEqualTo("Doe");
        assertThat(user.getPhoneNumber()).isEqualTo("+380501234567");
        assertThat(user.getRoles()).containsExactlyInAnyOrder(Role.BUILDER, Role.FOREMAN);
        assertThat(user.isEnabled()).isTrue();
        assertThat(user.getCreatedAt()).isNull();
    }

    @Test
    void toResponse_copiesAllFields() {
        Instant now = Instant.now();
        User user = User.builder()
                .id(UUID.randomUUID()).username("jdoe").email("jdoe@mail.com")
                .firstName("John").lastName("Doe").phoneNumber("+380501234567")
                .roles(new HashSet<>(Set.of(Role.FOREMAN, Role.SUPPLIER))).enabled(false).createdAt(now).updatedAt(now)
                .build();

        UserResponse response = mapper.toResponse(user);

        assertThat(response).usingRecursiveComparison().isEqualTo(user);
    }

    @Test
    void updateEntity_changesOnlyNonNullFields() {
        User user = User.builder()
                .id(UUID.randomUUID()).username("jdoe").email("jdoe@mail.com")
                .firstName("John").lastName("Doe").phoneNumber("+380501234567")
                .roles(new HashSet<>(Set.of(Role.CUSTOMER)))
                .build();

        mapper.updateEntity(new UpdateUserRequest("Johnny", null, null), user);

        assertThat(user.getFirstName()).isEqualTo("Johnny");
        assertThat(user.getLastName()).isEqualTo("Doe");
        assertThat(user.getPhoneNumber()).isEqualTo("+380501234567");
        assertThat(user.getUsername()).isEqualTo("jdoe");
        assertThat(user.getRoles()).containsExactly(Role.CUSTOMER);
    }
}
