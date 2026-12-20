package com.bricklayers.userservice.messaging;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KafkaTopics
  @version  1.0.0
  @since 12.12.2026
*/
public final class KafkaTopics {

    public static final String USER_EVENTS = "user.events";
    public static final String KEYCLOAK_EVENTS = "keycloak.events";
    public static final String KEYCLOAK_EVENTS_DLT = "keycloak.events.DLT";

    private KafkaTopics() {
    }
}
