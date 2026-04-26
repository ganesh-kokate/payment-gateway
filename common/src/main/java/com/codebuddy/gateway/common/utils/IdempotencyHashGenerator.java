package com.codebuddy.gateway.common.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;


@Component
@RequiredArgsConstructor
public class IdempotencyHashGenerator {

    private final ObjectMapper objectMapper;

    public String generate(Object request)
    {
        try {
            String json = objectMapper.writeValueAsString(request);

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(json.getBytes(StandardCharsets.UTF_8));

            return bytesToHex(hash);

        }
        catch (Exception e){
            throw new RuntimeException("Failed to generate hash", e);
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder(2 * bytes.length);
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

}
