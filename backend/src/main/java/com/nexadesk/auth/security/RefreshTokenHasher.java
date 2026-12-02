package com.nexadesk.auth.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

public final class RefreshTokenHasher {

    private static final SecureRandom RANDOM =
        new SecureRandom();

    private RefreshTokenHasher() {}

    public static String generate() {

        byte[] bytes = new byte[32];

        RANDOM.nextBytes(bytes);

        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);
    }

    public static String hash(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException(
                "Refresh token is required"
            );
        }

        try {

            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            byte[] hashed = digest.digest(
                rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashed);

        } catch (NoSuchAlgorithmException ex) {

            throw new IllegalStateException(
                "SHA-256 unavailable",
                ex
            );
        }
    }
}