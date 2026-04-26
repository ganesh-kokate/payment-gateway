package com.codebuddy.gateway.payments.services;

import com.codebuddy.gateway.common.requests.PaymentRequest;
import com.codebuddy.gateway.common.response.PaymentResponse;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {


     @Transactional
     public PaymentResponse process(PaymentRequest request) {
          return new PaymentResponse();
     }
}
