package com.example.controller;

import com.example.service.LoginAnomalyService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class LoginController {

    private final LoginAnomalyService anomalyService;

    public LoginController(LoginAnomalyService anomalyService) {
        this.anomalyService = anomalyService;
    }

    @PostMapping("/login")
    public Map<String, Object> login(
            @RequestParam String userId,
            @RequestParam String ip) {

        boolean suspicious = anomalyService.isSuspicious(userId, ip);

        if (suspicious) {
            return Map.of(
                    "status", "BLOCKED",
                    "reason", "Suspicious login detected"
            );
        }

        return Map.of(
                "status", "ALLOWED",
                "message", "Login successful"
        );
    }
}
