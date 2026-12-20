package com.bricklayers.keycloak.kafka;

import org.keycloak.Config;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.EventListenerProviderFactory;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KafkaEventListenerProviderFactory
  @version  1.0.0
  @since 12.12.2026
*/
public class KafkaEventListenerProviderFactory implements EventListenerProviderFactory {

    public static final String ID = "kafka";

    private KafkaEventPublisher publisher;

    @Override
    public EventListenerProvider create(KeycloakSession session) {
        return new KafkaEventListenerProvider(session, publisher);
    }

    @Override
    public void init(Config.Scope config) {
        String bootstrapServers = env("KAFKA_BOOTSTRAP_SERVERS", "kafka:9092");
        String topic = env("KAFKA_KEYCLOAK_EVENTS_TOPIC", "keycloak.events");
        publisher = new KafkaEventPublisher(bootstrapServers, topic);
    }

    @Override
    public void postInit(KeycloakSessionFactory factory) {
    }

    @Override
    public void close() {
        if (publisher != null) {
            publisher.close();
        }
    }

    @Override
    public String getId() {
        return ID;
    }

    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
