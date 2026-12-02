package com.nexadesk.auth.service;

import com.nexadesk.auth.dto.LoginRequest;

import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class CredentialService {

    private final AuthenticationManager authenticationManager;
    private final PasswordService passwords;

    public CredentialService(
            AuthenticationManager authenticationManager,
            PasswordService passwords) {

        this.authenticationManager = authenticationManager;
        this.passwords = passwords;
    }

    public Authentication authenticate(LoginRequest request) {

        if (request == null ||
                request.email() == null ||
                request.email().isBlank()) {

            throw new BadCredentialsException(
                "Invalid email or password"
            );
        }

        try {
            passwords.validatePassword(request.password());
        } catch (IllegalArgumentException ex) {
            throw new BadCredentialsException(
                "Invalid email or password"
            );
        }

        String email = request.email()
            .strip()
            .toLowerCase(Locale.ROOT);

        try {

            return authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken
                    .unauthenticated(
                        email,
                        request.password()
                    )
            );

        } catch (BadCredentialsException |
                 AccountStatusException ex) {

            throw new BadCredentialsException(
                "Invalid email or password"
            );
        }
    }
}