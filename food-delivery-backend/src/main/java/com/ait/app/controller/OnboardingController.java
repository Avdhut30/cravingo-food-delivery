package com.ait.app.controller;

import com.ait.app.dto.OnboardingRequest;
import com.ait.app.entity.OnboardingApplication;
import com.ait.app.service.OnboardingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.*;

@RestController
@RequiredArgsConstructor
public class OnboardingController {
    private final OnboardingService onboarding;
    public record Decision(String status, String note) {}
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<String> duplicate(org.springframework.dao.DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("This email, mobile, or profile is already in use. Refresh and check the application status.");
    }

    @PostMapping("/api/onboarding/applications")
    public ResponseEntity<Map<String,Object>> apply(@RequestBody OnboardingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore()).body(onboarding.apply(request));
    }
    @GetMapping("/api/onboarding/applications/{reference}")
    public ResponseEntity<Map<String,Object>> status(@PathVariable String reference) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(onboarding.status(reference));
    }
    @GetMapping("/api/admin/onboarding/applications")
    public List<OnboardingApplication> list() { return onboarding.list(); }
    @PostMapping("/api/admin/onboarding/applications/{id}/decision")
    public Map<String,Object> decide(@PathVariable String id, @RequestBody Decision decision, Principal principal) {
        if (decision == null) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "A decision is required");
        return onboarding.decide(id, decision.status(), decision.note(), principal.getName());
    }
}
