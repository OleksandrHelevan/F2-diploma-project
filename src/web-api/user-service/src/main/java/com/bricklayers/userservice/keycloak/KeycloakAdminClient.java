package com.bricklayers.userservice.keycloak;

import com.bricklayers.userservice.exception.ConflictException;
import com.bricklayers.userservice.exception.EmailAlreadyUsedException;
import com.bricklayers.userservice.exception.InvalidRequestException;
import com.bricklayers.userservice.exception.KeycloakException;
import com.bricklayers.userservice.exception.UserNotFoundException;
import com.bricklayers.userservice.model.Role;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KeycloakAdminClient
  @version  1.0.0
  @since 12.12.2026
*/
@Slf4j
@Component
public class KeycloakAdminClient {

    private static final ParameterizedTypeReference<Map<String, Object>> JSON_MAP = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<Map<String, Object>>> JSON_LIST = new ParameterizedTypeReference<>() {
    };
    private static final Set<String> APPLICATION_ROLES =
            Arrays.stream(Role.values()).map(Enum::name).collect(Collectors.toUnmodifiableSet());

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(5);

    private final RestClient restClient;
    private final KeycloakProperties properties;
    private final Map<Role, Map<String, Object>> roleRepresentations = new ConcurrentHashMap<>();
    private volatile AccessToken token;

    public KeycloakAdminClient(RestClient.Builder restClientBuilder, KeycloakProperties properties) {
        this.properties = properties;
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(READ_TIMEOUT);
        this.restClient = restClientBuilder
                .baseUrl(properties.serverUrl())
                .requestFactory(requestFactory)
                .build();
    }

    public boolean isAvailable() {
        try {
            restClient.get()
                    .uri("/realms/{realm}", properties.realm())
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (RestClientException e) {
            return false;
        }
    }

    public UUID createUser(String email, String firstName, String lastName, String password, boolean enabled) {
        Map<String, Object> user = Map.of(
                "username", email,
                "email", email,
                "firstName", firstName,
                "lastName", lastName,
                "enabled", enabled,
                "credentials", List.of(Map.of("type", "password", "value", password, "temporary", false)));
        try {
            URI location = restClient.post()
                    .uri("/admin/realms/{realm}/users", properties.realm())
                    .headers(this::authorize)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(user)
                    .retrieve()
                    .toBodilessEntity()
                    .getHeaders()
                    .getLocation();
            if (location == null) {
                throw new KeycloakException("Keycloak did not return the id of the created user");
            }
            String path = location.getPath();
            return UUID.fromString(path.substring(path.lastIndexOf('/') + 1));
        } catch (HttpClientErrorException.Conflict e) {
            throw new EmailAlreadyUsedException(email);
        } catch (HttpClientErrorException.BadRequest e) {
            throw new InvalidRequestException("error.identity-provider.rejected-user", e.getResponseBodyAsString());
        } catch (RestClientException e) {
            throw new KeycloakException("Could not create the user in Keycloak", e);
        }
    }

    public Optional<UUID> findUserIdByEmail(String email) {
        List<Map<String, Object>> users = call("find user by email", () -> restClient.get()
                .uri(uri -> uri.path("/admin/realms/{realm}/users")
                        .queryParam("email", email)
                        .queryParam("exact", true)
                        .build(properties.realm()))
                .headers(this::authorize)
                .retrieve()
                .body(JSON_LIST), null);
        return users == null || users.isEmpty()
                ? Optional.empty()
                : Optional.of(UUID.fromString((String) users.getFirst().get("id")));
    }

    public Optional<KeycloakUser> findUser(UUID userId) {
        Map<String, Object> user;
        try {
            user = restClient.get()
                    .uri("/admin/realms/{realm}/users/{id}", properties.realm(), userId)
                    .headers(this::authorize)
                    .retrieve()
                    .body(JSON_MAP);
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException e) {
            throw new KeycloakException("Keycloak could not read user " + userId, e);
        }
        List<Map<String, Object>> roleMappings = call("read roles of user " + userId, () -> restClient.get()
                .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", properties.realm(), userId)
                .headers(this::authorize)
                .retrieve()
                .body(JSON_LIST), userId);
        Set<Role> roles = EnumSet.noneOf(Role.class);
        if (roleMappings != null) {
            roleMappings.stream()
                    .map(mapping -> (String) mapping.get("name"))
                    .filter(APPLICATION_ROLES::contains)
                    .map(Role::valueOf)
                    .forEach(roles::add);
        }
        return Optional.of(new KeycloakUser(
                userId,
                (String) user.get("email"),
                (String) user.get("firstName"),
                (String) user.get("lastName"),
                Boolean.TRUE.equals(user.get("enabled")),
                roles));
    }

    public void updateUser(UUID userId, Consumer<Map<String, Object>> changes) {
        call("update user " + userId, () -> {
            Map<String, Object> user = restClient.get()
                    .uri("/admin/realms/{realm}/users/{id}", properties.realm(), userId)
                    .headers(this::authorize)
                    .retrieve()
                    .body(JSON_MAP);
            changes.accept(user);
            return restClient.put()
                    .uri("/admin/realms/{realm}/users/{id}", properties.realm(), userId)
                    .headers(this::authorize)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(user)
                    .retrieve()
                    .toBodilessEntity();
        }, userId);
    }

    public void setEnabled(UUID userId, boolean enabled) {
        updateUser(userId, user -> user.put("enabled", enabled));
    }

    public void logout(UUID userId) {
        call("log out user " + userId, () -> restClient.post()
                .uri("/admin/realms/{realm}/users/{id}/logout", properties.realm(), userId)
                .headers(this::authorize)
                .retrieve()
                .toBodilessEntity(), userId);
    }

    public void addRealmRoles(UUID userId, Collection<Role> roles) {
        changeRealmRoles(HttpMethod.POST, userId, roles);
    }

    public void removeRealmRoles(UUID userId, Collection<Role> roles) {
        changeRealmRoles(HttpMethod.DELETE, userId, roles);
    }

    public void deleteUser(UUID userId) {
        try {
            restClient.delete()
                    .uri("/admin/realms/{realm}/users/{id}", properties.realm(), userId)
                    .headers(this::authorize)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            log.info("Keycloak user {} was already deleted", userId);
        } catch (RestClientException e) {
            throw new KeycloakException("Could not delete user " + userId + " in Keycloak", e);
        }
    }

    private void changeRealmRoles(HttpMethod method, UUID userId, Collection<Role> roles) {
        if (roles.isEmpty()) {
            return;
        }
        List<Map<String, Object>> body = roles.stream().map(this::roleRepresentation).toList();
        call("change roles of user " + userId, () -> restClient.method(method)
                .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", properties.realm(), userId)
                .headers(this::authorize)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity(), userId);
    }

    private Map<String, Object> roleRepresentation(Role role) {
        return roleRepresentations.computeIfAbsent(role, r -> call("read role " + r, () -> restClient.get()
                .uri("/admin/realms/{realm}/roles/{name}", properties.realm(), r.name())
                .headers(this::authorize)
                .retrieve()
                .body(JSON_MAP), null));
    }

    private <T> T call(String action, Supplier<T> request, UUID userId) {
        try {
            return request.get();
        } catch (HttpClientErrorException.NotFound e) {
            if (userId != null) {
                throw new UserNotFoundException(userId);
            }
            throw new KeycloakException("Keycloak could not " + action + ": not found", e);
        } catch (HttpClientErrorException.Conflict e) {
            throw new ConflictException("error.identity-provider.rejected-request", errorMessage(e));
        } catch (HttpClientErrorException.BadRequest e) {
            throw new InvalidRequestException("error.identity-provider.rejected-request", errorMessage(e));
        } catch (RestClientException e) {
            throw new KeycloakException("Keycloak could not " + action, e);
        }
    }

    private static String errorMessage(HttpClientErrorException e) {
        String body = e.getResponseBodyAsString();
        return body.isBlank() ? e.getStatusText() : body;
    }

    private void authorize(HttpHeaders headers) {
        headers.setBearerAuth(accessToken());
    }

    private String accessToken() {
        AccessToken current = token;
        if (current == null || current.expiresSoon()) {
            synchronized (this) {
                current = token;
                if (current == null || current.expiresSoon()) {
                    current = requestToken();
                    token = current;
                }
            }
        }
        return current.value();
    }

    private AccessToken requestToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", properties.clientId());
        form.add("client_secret", properties.clientSecret());
        try {
            Map<String, Object> response = restClient.post()
                    .uri("/realms/{realm}/protocol/openid-connect/token", properties.realm())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(JSON_MAP);
            long expiresIn = ((Number) response.get("expires_in")).longValue();
            return new AccessToken((String) response.get("access_token"), Instant.now().plusSeconds(expiresIn));
        } catch (RestClientException e) {
            throw new KeycloakException("Could not get a service-account token from Keycloak", e);
        }
    }

    private record AccessToken(String value, Instant expiresAt) {
        boolean expiresSoon() {
            return expiresAt.isBefore(Instant.now().plusSeconds(30));
        }
    }
}
