package com.example.availability.controller;

import com.example.availability.entity.Availability;
import com.example.availability.service.AvailabilityService;
import jakarta.persistence.OptimisticLockException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/availability")
public class AvailabilityController {
    @Autowired
    private AvailabilityService service;

    @PostMapping("/reduce")
    public ResponseEntity<Map<String, Object>> reduceAvailability(
            @RequestBody Map<String, Object> request) {
        String resourceId = (String) request.get("resourceId");
        Integer quantity = (Integer) request.get("quantity");

        try {
            Availability availability = service.reduceAvailability(resourceId, quantity);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("resourceId", availability.getResourceId());
            response.put("remainingCount", availability.getAvailableCount());
            response.put("version", availability.getVersion());
            return ResponseEntity.ok(response);
        } catch (OptimisticLockException e) {
            System.out.println("OptimisticLockException caught: " + e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", "OptimisticLockException: Concurrent modification detected");
            response.put("exceptionType", "OptimisticLockException");
            return ResponseEntity.badRequest().body(response);
        } catch (ObjectOptimisticLockingFailureException e) {
            System.out.println("ObjectOptimisticLockingFailureException caught: " + e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", "ObjectOptimisticLockingFailureException: Version conflict detected");
            response.put("exceptionType", "ObjectOptimisticLockingFailureException");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}

