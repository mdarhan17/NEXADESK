package com.nexadesk.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class PasswordService {

    public static final int MIN_PASSWORD_LENGTH = 15;
    public static final int MAX_PASSWORD_BYTES = 72;

    private final PasswordEncoder passwordEncoder;

    public PasswordService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public void validatePassword(String password) {

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                "Password is required"
            );
        }

        if (password.codePointCount(0, password.length())
                < MIN_PASSWORD_LENGTH) {

            throw new IllegalArgumentException(
                "Password must contain at least 15 characters"
            );
        }

        if (!isSupportedInput(password)) {
            throw new IllegalArgumentException(
                "Password must not exceed 72 UTF-8 bytes " +
                "or contain unsupported characters"
            );
        }
    }

    private boolean isSupportedInput(String password) {

        return password != null
            && !password.isEmpty()
            && password.length() <= MAX_PASSWORD_BYTES
            && password.indexOf('\0') < 0
            && StandardCharsets.UTF_8.newEncoder()
                .canEncode(password)
            && password.getBytes(StandardCharsets.UTF_8)
                .length <= MAX_PASSWORD_BYTES;
    }

    public String encode(String rawPassword) {

        validatePassword(rawPassword);

        return passwordEncoder.encode(rawPassword);
    }

    public boolean matches(
            String rawPassword,
            String encodedPassword) {

        if (!isSupportedInput(rawPassword) ||
                encodedPassword == null ||
                encodedPassword.isBlank()) {

            return false;
        }

        try {

            return passwordEncoder.matches(
                rawPassword, encodedPassword
            );

        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    public boolean needsUpgrade(String encodedPassword) {

        if (encodedPassword == null ||
                encodedPassword.isBlank()) {
            return false;
        }

        try {
            return passwordEncoder.upgradeEncoding(
                encodedPassword
            );
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}