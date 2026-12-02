package com.nexadesk.common.controller;

import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, String>> health() {

        try {

            Integer result = jdbcTemplate.queryForObject(
                "SELECT 1", Integer.class
            );

            if (Integer.valueOf(1).equals(result)) {

                return ResponseEntity.ok(Map.of(
                    "application", "NexaDesk",
                    "status", "UP",
                    "database", "CONNECTED",
                    "version", "0.0.1"
                ));
            }

        } catch (DataAccessException exception) {
            // Keep database error details private.
        }

        return ResponseEntity.status(
            HttpStatus.SERVICE_UNAVAILABLE
        ).body(Map.of(
            "application", "NexaDesk",
            "status", "DOWN",
            "database", "DISCONNECTED",
            "version", "0.0.1"
        ));
    }
}
