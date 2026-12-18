package com.attendance.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;
import jakarta.annotation.PostConstruct;

@Service
public class FaceEncryptionService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    @Value("${app.face.encryption-key}")
    private String encryptionKey;

    public String encrypt(String plainText) throws Exception {

        byte[] key = Base64.getDecoder().decode(encryptionKey);

        if (key.length != 32) {
            throw new IllegalArgumentException(
                    "Face encryption key must be 32 bytes (Base64 encoded)."
            );
        }

        byte[] iv = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance(ALGORITHM);

        SecretKeySpec secretKey =
                new SecretKeySpec(key, "AES");

        GCMParameterSpec parameterSpec =
                new GCMParameterSpec(TAG_LENGTH, iv);

        cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);

        byte[] encrypted =
                cipher.doFinal(plainText.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        byte[] combined = new byte[iv.length + encrypted.length];

        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    public String decrypt(String encryptedText) throws Exception {

        byte[] key = Base64.getDecoder().decode(encryptionKey);

        if (key.length != 32) {
            throw new IllegalArgumentException(
                    "Face encryption key must be 32 bytes (Base64 encoded)."
            );
        }

        byte[] combined =
                Base64.getDecoder().decode(encryptedText);

        if (combined.length <= IV_LENGTH) {
            throw new IllegalArgumentException("Invalid encrypted face data.");
        }

        byte[] iv = java.util.Arrays.copyOfRange(
                combined, 0, IV_LENGTH
        );

        byte[] encrypted = java.util.Arrays.copyOfRange(
                combined, IV_LENGTH, combined.length
        );

        Cipher cipher = Cipher.getInstance(ALGORITHM);

        SecretKeySpec secretKey =
                new SecretKeySpec(key, "AES");

        GCMParameterSpec parameterSpec =
                new GCMParameterSpec(TAG_LENGTH, iv);

        cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);

        byte[] decrypted = cipher.doFinal(encrypted);

        return new String(
                decrypted,
                java.nio.charset.StandardCharsets.UTF_8
        );
    }

    public boolean isEncryptionConfigured() {
    try {
        byte[] key = Base64.getDecoder().decode(encryptionKey);
        return key.length == 32;
    } catch (Exception e) {
        return false;
    }
}

@PostConstruct
public void validateEncryptionKey() {
    if (!isEncryptionConfigured()) {
        throw new IllegalStateException(
                "Invalid FACE_ENCRYPTION_KEY. A valid Base64-encoded 32-byte key is required."
        );
    }
}

public boolean testEncryption() {
    try {
        String original = "face-embedding-test";

        String encrypted = encrypt(original);
        String decrypted = decrypt(encrypted);

        return original.equals(decrypted)
                && !original.equals(encrypted);

    } catch (Exception e) {
        return false;
    }
}
}

