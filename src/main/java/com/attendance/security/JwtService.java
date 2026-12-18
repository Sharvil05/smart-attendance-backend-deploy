package com.attendance.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class JwtService {

    private static final String HMAC_ALG = "HmacSHA256";
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    @Value("${app.jwt.secret:}")
    private String configuredSecret;

    @Value("${app.jwt.expiration-ms:86400000}")
    private long expirationMs;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private byte[] signingKey;

    @PostConstruct
    public void init() {
        if (configuredSecret != null && !configuredSecret.isBlank()) {
            byte[] keyBytes = configuredSecret.trim().getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length < 32) {
                throw new IllegalStateException("JWT_SECRET / app.jwt.secret must be at least 32 characters");
            }
            this.signingKey = keyBytes;
        } else {
            // Ephemeral key for local dev when JWT_SECRET is unset (session cookie still works across restarts)
            byte[] randomKey = new byte[32];
            new SecureRandom().nextBytes(randomKey);
            this.signingKey = randomKey;
            System.out.println("WARN: app.jwt.secret is not set; using ephemeral JWT signing key for this run.");
        }
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public String generateToken(String username, String role, String userId) {
        try {
            long nowSeconds = System.currentTimeMillis() / 1000L;
            long expSeconds = nowSeconds + Math.max(60L, expirationMs / 1000L);

            Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
            Map<String, Object> claims = new LinkedHashMap<>();
            claims.put("sub", username);
            claims.put("role", role);
            claims.put("uid", userId);
            claims.put("iat", nowSeconds);
            claims.put("exp", expSeconds);

            String headerPart = URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(header));
            String payloadPart = URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(claims));
            String signingInput = headerPart + "." + payloadPart;
            String signaturePart = sign(signingInput);

            return signingInput + "." + signaturePart;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate JWT token", e);
        }
    }

    public Map<String, Object> parseAndValidate(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return null;
        }

        try {
            String signingInput = parts[0] + "." + parts[1];
            String expectedSig = sign(signingInput);
            if (!MessageDigest.isEqual(
                    expectedSig.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }

            byte[] payloadBytes = URL_DECODER.decode(parts[1]);
            Map<String, Object> claims = objectMapper.readValue(
                    payloadBytes, new TypeReference<Map<String, Object>>() {});

            Object expObj = claims.get("exp");
            if (!(expObj instanceof Number)) {
                return null;
            }
            long exp = ((Number) expObj).longValue();
            long nowSeconds = System.currentTimeMillis() / 1000L;
            if (exp <= nowSeconds) {
                return null;
            }

            Object subObj = claims.get("sub");
            if (!(subObj instanceof String) || ((String) subObj).isBlank()) {
                return null;
            }
            return claims;
        } catch (Exception e) {
            return null;
        }
    }

    public String extractUsername(String token) {
        Map<String, Object> claims = parseAndValidate(token);
        return claims != null ? String.valueOf(claims.get("sub")) : null;
    }

    private String sign(String data) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALG);
        mac.init(new SecretKeySpec(signingKey, HMAC_ALG));
        byte[] digest = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return URL_ENCODER.encodeToString(digest);
    }
}
