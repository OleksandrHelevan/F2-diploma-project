package com.bricklayers.userservice.config;

import com.bricklayers.userservice.messaging.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;
import tools.jackson.core.JacksonException;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KafkaConfig
  @version  1.0.0
  @since 12.12.2026
*/
@Configuration
public class KafkaConfig {

    private static final int PARTITIONS = 3;

    @Bean
    NewTopic userEventsTopic() {
        return TopicBuilder.name(KafkaTopics.USER_EVENTS).partitions(PARTITIONS).replicas(1).build();
    }

    @Bean
    NewTopic keycloakEventsTopic() {
        return TopicBuilder.name(KafkaTopics.KEYCLOAK_EVENTS).partitions(PARTITIONS).replicas(1).build();
    }

    @Bean
    NewTopic keycloakEventsDeadLetterTopic() {
        return TopicBuilder.name(KafkaTopics.KEYCLOAK_EVENTS_DLT).partitions(PARTITIONS).replicas(1).build();
    }

    @Bean
    CommonErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafkaTemplate) {
        ExponentialBackOff backOff = new ExponentialBackOff(1_000, 2.0);
        backOff.setMaxInterval(30_000);
        backOff.setMaxElapsedTime(120_000);
        DefaultErrorHandler errorHandler =
                new DefaultErrorHandler(new DeadLetterPublishingRecoverer(kafkaTemplate), backOff);
        errorHandler.addNotRetryableExceptions(JacksonException.class, IllegalArgumentException.class);
        return errorHandler;
    }
}
