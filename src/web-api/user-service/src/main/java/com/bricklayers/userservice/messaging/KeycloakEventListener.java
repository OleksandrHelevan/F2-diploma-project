package com.bricklayers.userservice.messaging;

import com.bricklayers.userservice.keycloak.KeycloakProperties;
import com.bricklayers.userservice.service.KeycloakSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KeycloakEventListener
  @version  1.0.0
  @since 12.12.2026
*/
@Slf4j
@Component
@RequiredArgsConstructor
public class KeycloakEventListener {

    private final JsonMapper jsonMapper;
    private final KeycloakProperties keycloakProperties;
    private final KeycloakSyncService keycloakSyncService;

    @KafkaListener(topics = KafkaTopics.KEYCLOAK_EVENTS)
    public void onKeycloakEvent(ConsumerRecord<String, String> record) {
        KeycloakEvent event = jsonMapper.readValue(record.value(), KeycloakEvent.class);
        if (event.userId() == null || !keycloakProperties.realm().equals(event.realm())) {
            return;
        }
        log.debug("Keycloak {} event {} for user {}", event.kind(), event.type(), event.userId());
        keycloakSyncService.reconcile(UUID.fromString(event.userId()));
    }
}
