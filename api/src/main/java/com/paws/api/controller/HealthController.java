package com.paws.api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class HealthController {
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "OK");
    }

    // Optional: make the home page return a message too
    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of("message", "Paws API is running");
    }
}
