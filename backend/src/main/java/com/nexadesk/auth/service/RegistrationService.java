package com.nexadesk.auth.service;

import com.nexadesk.auth.dto.*;

import com.nexadesk.common.exception.BadRequestException;
import com.nexadesk.common.exception.DuplicateResourceException;

import com.nexadesk.user.entity.*;
import com.nexadesk.user.repository.*;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.Locale;

@Service
public class RegistrationService {

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordService passwords;

    public RegistrationService(
            UserRepository users,
            RoleRepository roles,
            PasswordService passwords) {

        this.users = users;
        this.roles = roles;
        this.passwords = passwords;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        if (request == null ||
                request.email() == null ||
                request.email().isBlank() ||
                request.fullName() == null ||
                request.fullName().isBlank()) {

            throw new BadRequestException(
                "Name and email are required"
            );
        }

        String email = request.email()
            .strip()
            .toLowerCase(Locale.ROOT);

        try {
            passwords.validatePassword(request.password());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException(ex.getMessage());
        }

        if (users.existsByEmailIgnoreCase(email)) {

            throw new DuplicateResourceException(
                "Email is already registered"
            );
        }

        Role employeeRole = roles
            .findByName(RoleName.EMPLOYEE)
            .orElseThrow(() ->
                new IllegalStateException(
                    "EMPLOYEE role is not configured"
                )
            );

        User user = new User(
            request.fullName().strip(),
            email,
            passwords.encode(request.password()),
            null
        );

        user.assignRole(employeeRole);

        try {

            users.saveAndFlush(user);

        } catch (DataIntegrityViolationException ex) {

            Throwable cause = ex;

            while (cause != null) {

                if (cause instanceof SQLException sql &&
                        sql.getErrorCode() == 1062) {

                    throw new DuplicateResourceException(
                        "Registration conflicts with an existing account"
                    );
                }

                cause = cause.getCause();
            }

            throw ex;
        }

        return new RegisterResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            RoleName.EMPLOYEE.name(),
            "Registration successful"
        );
    }
}