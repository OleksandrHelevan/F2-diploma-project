package com.bricklayers.keycloak.kafka;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.jboss.logging.Logger;

import java.util.Properties;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  KafkaEventPublisher
  @version  1.0.0
  @since 12.12.2026
*/
public class KafkaEventPublisher implements AutoCloseable {

    private static final Logger LOG = Logger.getLogger(KafkaEventPublisher.class);

    private final KafkaProducer<String, String> producer;
    private final String topic;

    public KafkaEventPublisher(String bootstrapServers, String topic) {
        this.topic = topic;
        Properties properties = new Properties();
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        properties.put(ProducerConfig.CLIENT_ID_CONFIG, "keycloak");
        properties.put(ProducerConfig.ACKS_CONFIG, "all");
        properties.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        properties.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, 2000);

        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(KafkaProducer.class.getClassLoader());
            this.producer = new KafkaProducer<>(properties, new StringSerializer(), new StringSerializer());
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
        LOG.infof("Publishing Keycloak events to Kafka topic %s at %s", topic, bootstrapServers);
    }

    public void publish(String key, String message) {
        try {
            producer.send(new ProducerRecord<>(topic, key, message), (metadata, error) -> {
                if (error != null) {
                    LOG.errorf(error, "Could not publish Keycloak event for %s", key);
                }
            });
        } catch (RuntimeException e) {
            LOG.errorf(e, "Could not publish Keycloak event for %s", key);
        }
    }

    @Override
    public void close() {
        producer.close();
    }
}
