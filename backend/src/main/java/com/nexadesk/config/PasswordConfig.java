package com.nexadesk.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder(
        @Value("${nexadesk.security.password.bcrypt-strength:12}")
        int strength) {

        if (strength < 10 || strength > 14) {
            throw new IllegalArgumentException(
                "BCrypt strength must be between 10 and 14"
            );
        }

        return new BCryptPasswordEncoder(strength);
    }
}