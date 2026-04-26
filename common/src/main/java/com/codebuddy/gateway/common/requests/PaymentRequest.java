package com.codebuddy.gateway.common.requests;

import lombok.Data;

@Data
public class PaymentRequest {
    private int amount;
    private String currency;
}
