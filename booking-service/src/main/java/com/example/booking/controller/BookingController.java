package com.example.booking.controller;

import com.example.booking.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/book")
public class BookingController {
    @Autowired
    private BookingService bookingService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> book(@RequestBody Map<String, Object> request) {
        String resourceId = (String) request.get("resourceId");
        Integer quantity = (Integer) request.get("quantity");

        Map<String, Object> result = bookingService.book(resourceId, quantity);
        
        if (Boolean.TRUE.equals(result.get("success"))) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping("/concurrent")
    public ResponseEntity<Map<String, Object>> concurrentBookings(@RequestBody Map<String, Object> request) {
        String resourceId = (String) request.get("resourceId");
        Integer quantity = (Integer) request.get("quantity");
        Integer threadCount = (Integer) request.getOrDefault("threadCount", 5);

        bookingService.simulateConcurrentBookings(resourceId, quantity, threadCount);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Concurrent booking simulation completed. Check logs for details.");
        return ResponseEntity.ok(response);
    }
}

