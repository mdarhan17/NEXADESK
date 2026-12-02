package com.nexadesk.common.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, String> health() {

        return Map.of(
            "application", "NexaDesk",
            "status", "UP",
            "database", "NOT_CONFIGURED",
            "version", "0.0.1"
        );
    }
}
