package com.bricklayers.userservice.messaging;

import com.bricklayers.userservice.model.OutboxEvent;
import com.bricklayers.userservice.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  OutboxPublisher
  @version  1.0.0
  @since 12.12.2026
*/
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private static final int BATCH_SIZE = 100;
    private static final long SEND_TIMEOUT_SECONDS = 10;
    private static final Duration RETENTION = Duration.ofDays(7);

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final TransactionTemplate transactionTemplate;

    @Scheduled(fixedDelay = 1_000)
    public void publishPending() {
        transactionTemplate.executeWithoutResult(status -> {
            List<OutboxEvent> events = outboxEventRepository.lockUnpublished(BATCH_SIZE);
            for (OutboxEvent event : events) {
                if (!send(event)) {
                    return;
                }
                event.setPublishedAt(Instant.now());
            }
        });
    }

    @Scheduled(cron = "0 0 * * * *")
    public void deleteOldPublished() {
        Integer deleted = transactionTemplate.execute(status ->
                outboxEventRepository.deletePublishedBefore(Instant.now().minus(RETENTION)));
        if (deleted != null && deleted > 0) {
            log.info("Deleted {} published outbox events", deleted);
        }
    }

    private boolean send(OutboxEvent event) {
        try {
            kafkaTemplate.send(KafkaTopics.USER_EVENTS, event.getAggregateId().toString(), event.getPayload())
                    .get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e) {
            log.warn("Could not publish outbox event {}, will retry", event.getId(), e);
            return false;
        }
    }
}
