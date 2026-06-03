package com.example.alertnoisereduction.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/")
public class HealthController {

    @Value("${project.name}")
    private String projectName;

    @Value("${project.version}")
    private String version;

    @Value("${project.api.v1.prefix}")
    private String apiPrefix;

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> root() {
        Map<String, Object> response = new HashMap<>();
        response.put("name", projectName);
        response.put("version", version);
        response.put("status", "running");
        response.put("docs", "/swagger-ui.html");
        response.put("openapi", apiPrefix + "/openapi.json");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "healthy");
        return ResponseEntity.ok(response);
    }
}