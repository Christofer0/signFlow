package com.brillian.signflow.service.signature;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SignatureHashService {

    /**
     * Generate deterministic hash untuk setiap signature event.
     * Hash = SHA-256(requestId + lecturerId + level + signedAt)
     */
    public String generateSignatureHash(UUID requestId, UUID lecturerId,
                                         Integer level, LocalDateTime signedAt) {
        String raw = requestId.toString()
                + lecturerId.toString()
                + level
                + signedAt.toString();
        return sha256(raw);
    }

    /**
     * Generate unique verification token untuk dokumen final.
     * Token = SHA-256(requestId + approvedAt + secret)
     */
    public String generateVerificationToken(UUID requestId, LocalDateTime approvedAt) {
        String secret = "SURAT-MENYURAT-SECRET-2024"; // inject dari application.properties
        String raw = requestId.toString() + approvedAt.toString() + secret;
        return sha256(raw);
    }

    /**
     * Hash file PDF untuk integrity check.
     */
    public String hashFile(byte[] fileBytes) {
        return sha256(new String(fileBytes));
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}