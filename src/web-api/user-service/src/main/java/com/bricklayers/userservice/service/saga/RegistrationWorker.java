package com.bricklayers.userservice.service.saga;

import com.bricklayers.userservice.repository.RegistrationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  RegistrationWorker
  @version  1.0.0
  @since 12.12.2026
*/
@Slf4j
@Component
@RequiredArgsConstructor
public class RegistrationWorker {

    private static final int BATCH_SIZE = 20;
    private static final Duration LEASE = Duration.ofSeconds(30);

    private final RegistrationRepository registrationRepository;
    private final RegistrationSaga registrationSaga;
    private final TransactionTemplate transactionTemplate;

    @Scheduled(fixedDelay = 2_000)
    public void processDue() {
        List<UUID> due;
        try {
            due = transactionTemplate.execute(status -> {
                List<UUID> ids = registrationRepository.lockDue(BATCH_SIZE);
                if (!ids.isEmpty()) {
                    registrationRepository.lease(ids, Instant.now().plus(LEASE));
                }
                return ids;
            });
        } catch (RuntimeException e) {
            log.warn("Could not load pending registrations", e);
            return;
        }
        if (due != null) {
            due.forEach(registrationSaga::advance);
        }
    }
}
