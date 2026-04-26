package com.codebuddy.gateway.payments.scheduler;

import com.codebuddy.gateway.payments.repositories.IdempotencyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class IdempotencyCleanupJob {

    private final IdempotencyRepository idempotencyRepository;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void cleanupOldIdempotencyRecords() {
        log.info("Starting cleanup of old idempotency records...");
        LocalDateTime expiryTime = LocalDateTime.now().minusHours(24);
        idempotencyRepository.deleteByCreatedAtBefore(expiryTime);
        log.info("Cleanup of idempotency records completed for records older than {}", expiryTime);
    }
}
