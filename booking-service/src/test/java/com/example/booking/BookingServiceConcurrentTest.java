package com.example.booking;

import com.example.booking.client.AvailabilityClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestPropertySource(properties = {
    "availability.service.url=http://localhost:8080"
})
public class BookingServiceConcurrentTest {
    @Autowired
    private AvailabilityClient availabilityClient;

    @Test
    public void testConcurrentBookingRequests() throws InterruptedException {
        int threadCount = 5;
        String resourceId = "RESOURCE-001";
        int quantity = 1;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    latch.await();
                    var result = availabilityClient.reduceAvailability(resourceId, quantity);
                    if (Boolean.TRUE.equals(result.get("success"))) {
                        successCount.incrementAndGet();
                        System.out.println("Thread " + Thread.currentThread().getName() + 
                            " - SUCCESS: Version=" + result.get("version"));
                    } else {
                        failureCount.incrementAndGet();
                        System.out.println("Thread " + Thread.currentThread().getName() + 
                            " - FAILED: " + result.get("error"));
                    }
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                    System.out.println("Thread " + Thread.currentThread().getName() + 
                        " - EXCEPTION: " + e.getClass().getSimpleName());
                }
            });
        }

        Thread.sleep(100);
        latch.countDown();
        
        Thread.sleep(3000);
        executor.shutdown();

        System.out.println("Success: " + successCount.get() + ", Failures: " + failureCount.get());
        
        assertTrue(successCount.get() > 0, "At least one booking should succeed");
        assertTrue(failureCount.get() > 0, "Some bookings should fail due to optimistic locking");
    }
}

