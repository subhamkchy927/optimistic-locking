package com.example.availability.config;

import com.example.availability.entity.Availability;
import com.example.availability.repository.AvailabilityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    @Autowired
    private AvailabilityRepository repository;

    @Override
    public void run(String... args) {
        if (repository.findByResourceId("RESOURCE-001").isEmpty()) {
            Availability availability = new Availability("RESOURCE-001", 3);
            repository.save(availability);
            System.out.println("Initialized availability: RESOURCE-001 with count 3");
        }
    }
}

