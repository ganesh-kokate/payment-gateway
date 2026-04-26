package com.codebuddy.gateway.api.payments;

import com.codebuddy.gateway.common.requests.PaymentRequest;
import com.codebuddy.gateway.common.response.PaymentResponse;
import com.codebuddy.gateway.payments.PaymentFacade;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentFacade paymentFacade;

    @GetMapping("/{id}")
    public String getPaymentDetails()
    {
        return null;
    }

    @PostMapping
    public PaymentResponse pay(
            @RequestBody PaymentRequest paymentRequest,
            @RequestHeader(value="idempotencyKey" , required = true) String key
    ) throws Exception
    {
        return paymentFacade.createPayment(paymentRequest, key);
    }

}
