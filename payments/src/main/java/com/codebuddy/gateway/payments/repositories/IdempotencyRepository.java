package com.codebuddy.gateway.payments.repositories;

import com.codebuddy.gateway.payments.models.IdempotencyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

public interface IdempotencyRepository extends JpaRepository<IdempotencyEntity,String> {
    void deleteByCreatedAtBefore(LocalDateTime expiryTime);
}
