package com.example.availability.service;

import com.example.availability.entity.Availability;
import com.example.availability.repository.AvailabilityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AvailabilityService {
    @Autowired
    private AvailabilityRepository repository;

    @Transactional
    public Availability reduceAvailability(String resourceId, int quantity) {
        Availability availability = repository.findByResourceId(resourceId)
                .orElseThrow(() -> new RuntimeException("Resource not found: " + resourceId));

        System.out.println("Thread: " + Thread.currentThread().getName() + 
            " - Version before update: " + availability.getVersion() + 
            ", Available count: " + availability.getAvailableCount());

        if (availability.getAvailableCount() < quantity) {
            throw new RuntimeException("Insufficient availability. Available: " + availability.getAvailableCount() + ", Requested: " + quantity);
        }

        availability.setAvailableCount(availability.getAvailableCount() - quantity);
        Availability saved = repository.save(availability);
        
        System.out.println("Thread: " + Thread.currentThread().getName() + 
            " - Version after update: " + saved.getVersion());
        
        return saved;
    }
}

