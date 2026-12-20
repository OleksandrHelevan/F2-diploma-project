package com.bricklayers.userservice.mapper;

import com.bricklayers.userservice.dto.UpdateUserRequest;
import com.bricklayers.userservice.dto.UserResponse;
import com.bricklayers.userservice.model.Role;
import com.bricklayers.userservice.model.User;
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
    void toResponse_copiesAllFields() {
        Instant now = Instant.now();
        User user = User.builder()
                .id(UUID.randomUUID()).email("jdoe@mail.com")
                .firstName("John").lastName("Doe").phoneNumber("+380501234567")
                .roles(new HashSet<>(Set.of(Role.FOREMAN, Role.SUPPLIER)))
                .locked(true).lastSeenAt(now).createdAt(now).updatedAt(now)
                .build();

        UserResponse response = mapper.toResponse(user);

        assertThat(response).usingRecursiveComparison().isEqualTo(user);
    }

    @Test
    void updateEntity_changesOnlyNonNullFields() {
        User user = User.builder()
                .id(UUID.randomUUID()).email("jdoe@mail.com")
                .firstName("John").lastName("Doe").phoneNumber("+380501234567")
                .roles(new HashSet<>(Set.of(Role.CUSTOMER)))
                .build();

        mapper.updateEntity(new UpdateUserRequest("Johnny", null, null), user);

        assertThat(user.getFirstName()).isEqualTo("Johnny");
        assertThat(user.getLastName()).isEqualTo("Doe");
        assertThat(user.getPhoneNumber()).isEqualTo("+380501234567");
        assertThat(user.getEmail()).isEqualTo("jdoe@mail.com");
        assertThat(user.getRoles()).containsExactly(Role.CUSTOMER);
    }
}
