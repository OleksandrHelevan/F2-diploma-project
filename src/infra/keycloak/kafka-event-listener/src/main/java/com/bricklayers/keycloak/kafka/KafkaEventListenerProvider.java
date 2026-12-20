package com.bricklayers.keycloak.kafka;

import org.keycloak.events.Event;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.EventType;
import org.keycloak.events.admin.AdminEvent;
import org.keycloak.events.admin.ResourceType;
import org.keycloak.models.AbstractKeycloakTransaction;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.util.JsonSerialization;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KafkaEventListenerProvider
  @version  1.0.0
  @since 12.12.2026
*/
public class KafkaEventListenerProvider implements EventListenerProvider {

    private static final Logger LOG = Logger.getLogger(KafkaEventListenerProvider.class);
    private static final Pattern USER_PATH = Pattern.compile("^users/([0-9a-fA-F-]{36})(/.*)?$");
    private static final Set<EventType> USER_EVENT_TYPES = EnumSet.of(
            EventType.REGISTER,
            EventType.UPDATE_PROFILE,
            EventType.UPDATE_EMAIL,
            EventType.VERIFY_EMAIL,
            EventType.DELETE_ACCOUNT);
    private static final Set<ResourceType> ADMIN_RESOURCE_TYPES = EnumSet.of(
            ResourceType.USER,
            ResourceType.REALM_ROLE_MAPPING);

    private final KeycloakSession session;
    private final KafkaEventPublisher publisher;

    public KafkaEventListenerProvider(KeycloakSession session, KafkaEventPublisher publisher) {
        this.session = session;
        this.publisher = publisher;
    }

    @Override
    public void onEvent(Event event) {
        if (event.getUserId() == null || !USER_EVENT_TYPES.contains(event.getType())) {
            return;
        }
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("id", event.getId());
        message.put("kind", "USER");
        message.put("type", event.getType().name());
        message.put("realm", realmName(event.getRealmId()));
        message.put("userId", event.getUserId());
        message.put("time", event.getTime());
        publishAfterCommit(event.getUserId(), message);
    }

    @Override
    public void onEvent(AdminEvent event, boolean includeRepresentation) {
        if (event.getResourcePath() == null || !ADMIN_RESOURCE_TYPES.contains(event.getResourceType())) {
            return;
        }
        Matcher matcher = USER_PATH.matcher(event.getResourcePath());
        if (!matcher.matches()) {
            return;
        }
        String userId = matcher.group(1);
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("id", event.getId());
        message.put("kind", "ADMIN");
        message.put("type", event.getOperationType().name());
        message.put("resourceType", event.getResourceType().name());
        message.put("resourcePath", event.getResourcePath());
        message.put("realm", realmName(event.getRealmId()));
        message.put("userId", userId);
        message.put("time", event.getTime());
        publishAfterCommit(userId, message);
    }

    private void publishAfterCommit(String key, Map<String, Object> message) {
        String json;
        try {
            json = JsonSerialization.writeValueAsString(message);
        } catch (IOException e) {
            LOG.errorf(e, "Could not serialize Keycloak event for %s", key);
            return;
        }
        session.getTransactionManager().enlistAfterCompletion(new AbstractKeycloakTransaction() {
            @Override
            protected void commitImpl() {
                publisher.publish(key, json);
            }

            @Override
            protected void rollbackImpl() {
            }
        });
    }

    private String realmName(String realmId) {
        RealmModel realm = realmId == null ? null : session.realms().getRealm(realmId);
        return realm == null ? realmId : realm.getName();
    }

    @Override
    public void close() {
    }
}
