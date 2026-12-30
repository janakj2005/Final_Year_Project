package com.healthcare.healthcare_system.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.healthcare.healthcare_system.client.MlServiceClient;

@RestController
@RequestMapping("/api/ml")
public class MlController {

    private final MlServiceClient mlServiceClient;

    public MlController(MlServiceClient mlServiceClient) {
        this.mlServiceClient = mlServiceClient;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<?, ?>> checkMlHealth() {

        return ResponseEntity.ok(
                mlServiceClient.checkHealth()
        );
    }
}