package com.codebuddy.gateway.payments.repositories;

import com.codebuddy.gateway.payments.models.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

@org.springframework.stereotype.Repository

public interface Repository extends JpaRepository<PaymentEntity,Long> {
}
