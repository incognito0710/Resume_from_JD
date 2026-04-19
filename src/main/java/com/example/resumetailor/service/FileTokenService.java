package com.example.resumetailor.service;

import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.UUID;

@Service
public class FileTokenService {

    public String createToken(String outputId) {
        String payload = outputId + ":" + UUID.randomUUID();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes());
    }

    public String parseOutputId(String token) {
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(token));
            String[] parts = decoded.split(":", 2);
            if (parts.length < 1 || parts[0].isBlank()) {
                throw new IllegalArgumentException("Invalid token");
            }
            return parts[0];
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid download token", ex);
        }
    }
}
