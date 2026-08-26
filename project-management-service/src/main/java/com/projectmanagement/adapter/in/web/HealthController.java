package com.projectmanagement.adapter.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Simple liveness / readiness probe endpoint.
 *
 * <p>This endpoint is intentionally unauthenticated so that load balancers and
 * container orchestrators can poll it without credentials.
 */
@RestController
@RequestMapping("/health")
public class HealthController {

    /**
     * Returns a minimal health payload.
     *
     * @return 200 OK with {@code {"status":"UP"}}
     */
    @GetMapping
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
