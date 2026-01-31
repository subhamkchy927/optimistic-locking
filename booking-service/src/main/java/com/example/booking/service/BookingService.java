package com.example.booking.service;

import com.example.booking.client.AvailabilityClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class BookingService {
    @Autowired
    private AvailabilityClient availabilityClient;

    public Map<String, Object> book(String resourceId, int quantity) {
        return availabilityClient.reduceAvailability(resourceId, quantity);
    }

    public void simulateConcurrentBookings(String resourceId, int quantity, int threadCount) {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadNum = i;
            executor.submit(() -> {
                try {
                    latch.await();
                    System.out.println("Thread " + Thread.currentThread().getName() + " starting booking...");
                    
                    Map<String, Object> result = availabilityClient.reduceAvailability(resourceId, quantity);
                    
                    if (Boolean.TRUE.equals(result.get("success"))) {
                        successCount.incrementAndGet();
                        System.out.println("Thread " + Thread.currentThread().getName() + 
                            " SUCCESS - Remaining: " + result.get("remainingCount") + 
                            ", Version: " + result.get("version"));
                    } else {
                        failureCount.incrementAndGet();
                        System.out.println("Thread " + Thread.currentThread().getName() + 
                            " FAILED - " + result.get("error"));
                    }
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                    System.out.println("Thread " + Thread.currentThread().getName() + 
                        " EXCEPTION - " + e.getClass().getSimpleName() + ": " + e.getMessage());
                }
            });
        }

        try {
            Thread.sleep(100);
            System.out.println("Starting all threads simultaneously...");
            latch.countDown();
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        executor.shutdown();
        while (!executor.isTerminated()) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("\n=== Results ===");
        System.out.println("Successful bookings: " + successCount.get());
        System.out.println("Failed bookings: " + failureCount.get());
    }
}

