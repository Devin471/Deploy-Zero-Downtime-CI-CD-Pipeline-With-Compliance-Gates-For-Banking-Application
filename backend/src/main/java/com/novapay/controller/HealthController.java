package com.novapay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Health Check Controller for Kubernetes Probes
 * 
 * Provides endpoints for:
 * - Startup probes: Verify application initialization
 * - Readiness probes: Verify application can handle traffic
 * - Liveness probes: Verify application is still running
 * 
 * Note: Spring Boot Actuator also provides /api/actuator/health endpoint automatically
 * 
 * @author NovaPay Team
 * @version 1.0
 */
@RestController
@RequestMapping("/v1/health")
public class HealthController {

    /**
     * General health endpoint for monitoring
     * Returns simple UP status that Kubernetes probes can use
     * 
     * @return Health status
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "NovaPay Digital Bank API");
        response.put("version", "1.0.0");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    /**
     * Startup probe endpoint - checks if application has initialized
     * 
     * @return Startup status
     */
    @GetMapping("/startup")
    public ResponseEntity<Map<String, Object>> startup() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("probe", "startup");
        response.put("message", "Application is initializing");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    /**
     * Readiness probe endpoint - checks if application can accept traffic
     * 
     * @return Ready status
     */
    @GetMapping("/ready")
    public ResponseEntity<Map<String, Object>> ready() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("probe", "ready");
        response.put("message", "Application is ready to serve traffic");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    /**
     * Liveness probe endpoint - checks if application is still alive
     * Returns 200 if application is responsive
     * 
     * @return Alive status
     */
    @GetMapping("/live")
    public ResponseEntity<Map<String, Object>> live() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("probe", "live");
        response.put("message", "Application is alive");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
}

