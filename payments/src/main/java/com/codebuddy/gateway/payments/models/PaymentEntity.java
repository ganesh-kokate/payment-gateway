package com.codebuddy.gateway.payments.models;


import com.codebuddy.gateway.common.enums.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "payments")
public class PaymentEntity {
    @Id
    private Long id;

    @Column(name = "amount")
    private int amount;

    @Column(name = "currency")
    String currency;

    @Column(name = "status")
    Status status;

    @Column(name = "created_at")
    Date createdAt;

    @Column(name = "idempotency_key")
    String idempotencyKey;

}
