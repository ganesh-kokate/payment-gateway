package com.codebuddy.gateway.payments;

import com.codebuddy.gateway.common.enums.IStatus;
import com.codebuddy.gateway.common.exceptions.IdempotencyException;
import com.codebuddy.gateway.common.requests.PaymentRequest;
import com.codebuddy.gateway.common.response.PaymentResponse;
import com.codebuddy.gateway.common.utils.IdempotencyHashGenerator;
import com.codebuddy.gateway.payments.models.IdempotencyEntity;
import com.codebuddy.gateway.payments.repositories.IdempotencyRepository;
import com.codebuddy.gateway.payments.services.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PaymentFacade {
    private final IdempotencyHashGenerator hashGenerator;
    private final PaymentService paymentService;
    private final IdempotencyRepository repo;
    private final ObjectMapper objectMapper;

    public PaymentResponse createPayment(PaymentRequest request, String key) throws Exception {

        String requestHash = hashGenerator.generate(request);

        Optional<IdempotencyEntity> existing = repo.findById(key);

        if (existing.isPresent()) {
            IdempotencyEntity entity = existing.get();
            if (!entity.getRequestHash().equals(requestHash)) {
                throw new IdempotencyException("Idempotency key reused with different request");
            }

            if (IStatus.IN_PROGRESS.equals(entity.getStatus())) {
                throw new IdempotencyException("Request is already in progress");
            }

            if (IStatus.FAILED.equals(entity.getStatus())) {
                throw new RuntimeException("Previous generic failure: " + entity.getResponseBody());
            }

            try {
                return objectMapper.readValue(entity.getResponseBody(), PaymentResponse.class);
            } catch (Exception e) {
                throw new IdempotencyException("Failed to parse stored response");
            }
        }

        IdempotencyEntity record = new IdempotencyEntity();
        record.setIdempotencyKey(key);
        record.setRequestHash(requestHash);
        record.setStatus(IStatus.IN_PROGRESS);
        record.setCreatedAt(LocalDateTime.now());

        try {
            repo.saveAndFlush(record);
        } catch (DataIntegrityViolationException e) {
            throw new IdempotencyException("Concurrent request is already processing");
        }

        PaymentResponse response;
        try {
            response = paymentService.process(request);
            record.setStatus(IStatus.SUCCESS);
            record.setResponseBody(objectMapper.writeValueAsString(response));
            record.setHttpStatus(200);
            repo.save(record);
        } catch (Exception processException) {
            record.setStatus(IStatus.FAILED);
            record.setResponseBody(processException.getMessage());
            record.setHttpStatus(500);
            repo.save(record);
            throw processException;
        }

        return response;
    }
}
