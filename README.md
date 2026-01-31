# Spring Boot Optimistic Locking Demo

A learning project demonstrating JPA optimistic locking using `@Version` annotation.

## Project Structure

- **availability-service**: Manages resource availability with optimistic locking
- **booking-service**: Simulates concurrent booking requests

## Features

- JPA `@Version` for optimistic locking
- H2 in-memory database with SQL logging
- Concurrent request simulation using ExecutorService
- Exception handling for OptimisticLockException
- REST APIs for testing

## How to Run

1. Start availability-service:
   ```bash
   cd availability-service
   mvn spring-boot:run
   ```

2. Start booking-service (in a new terminal):
   ```bash
   cd booking-service
   mvn spring-boot:run
   ```

3. Test concurrent bookings:
   ```bash
   POST http://localhost:8081/book/concurrent
   Body: {
     "resourceId": "RESOURCE-001",
     "quantity": 1,
     "threadCount": 5
   }
   ```

## H2 Console

- Availability Service: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:availabilitydb`
- Username: `sa`
- Password: (empty)

## Technologies

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- Hibernate
- H2 Database
- Maven

