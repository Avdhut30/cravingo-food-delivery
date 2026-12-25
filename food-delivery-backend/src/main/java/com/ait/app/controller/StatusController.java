package com.ait.app.controller;

import java.util.Map;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatusController {
    @GetMapping("/api/auth/me")
    public Map<String, Object> currentAccount(Authentication authentication) {
        return Map.of("username", authentication.getName(), "authorities", authentication.getAuthorities());
    }

    @GetMapping("/")
    public Map<String, String> status() {
        return Map.of("status", "UP", "message", "Food Delivery backend is running");
    }
}
