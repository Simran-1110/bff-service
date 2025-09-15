package com.nuclei.bff.controllers;

import io.grpc.ManagedChannel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
@Slf4j
public class HealthController {

    private final ManagedChannel userChannel;
    private final ManagedChannel productChannel;
    private final ManagedChannel orderChannel;

    @GetMapping("/grpc")
    public ResponseEntity<Map<String, Object>> checkGrpcHealth() {
        Map<String, Object> healthStatus = new HashMap<>();
        
        // Check User Service
        Map<String, Object> userService = new HashMap<>();
        userService.put("host", "localhost:9092");
        userService.put("status", getChannelStatus(userChannel));
        healthStatus.put("userService", userService);
        
        // Check Product Service
        Map<String, Object> productService = new HashMap<>();
        productService.put("host", "localhost:9091");
        productService.put("status", getChannelStatus(productChannel));
        healthStatus.put("productService", productService);
        
        // Check Order Service
        Map<String, Object> orderService = new HashMap<>();
        orderService.put("host", "localhost:9093");
        orderService.put("status", getChannelStatus(orderChannel));
        healthStatus.put("orderService", orderService);
        
        return ResponseEntity.ok(healthStatus);
    }

    private String getChannelStatus(ManagedChannel channel) {
        if (channel == null) {
            return "NULL_CHANNEL";
        }
        
        if (channel.isShutdown()) {
            return "SHUTDOWN";
        }
        
        if (channel.isTerminated()) {
            return "TERMINATED";
        }
        
        return "ACTIVE";
    }
}
