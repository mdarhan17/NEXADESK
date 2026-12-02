package com.nexadesk.auth.security;

import com.nexadesk.user.entity.User;
import com.nexadesk.user.repository.UserRepository;

import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class DatabaseUserDetailsService
        implements UserDetailsService {

    private final UserRepository users;

    public DatabaseUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {

        if (username == null || username.isBlank()) {
            throw new UsernameNotFoundException(
                "Invalid credentials"
            );
        }

        String email = username.strip()
            .toLowerCase(Locale.ROOT);

        User user = users.findByEmailIgnoreCase(email)
            .orElseThrow(() ->
                new UsernameNotFoundException(
                    "Invalid credentials"
                )
            );

        String[] authorities = user.getRoles()
            .stream()
            .map(role -> "ROLE_" + role.getName().name())
            .sorted()
            .toArray(String[]::new);

        return org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail())
            .password(user.getPasswordHash())
            .authorities(authorities)
            .disabled(!user.isActive())
            .build();
    }
}