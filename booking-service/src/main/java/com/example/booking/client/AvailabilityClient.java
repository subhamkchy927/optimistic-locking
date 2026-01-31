package com.example.booking.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class AvailabilityClient {
    @Autowired
    private RestTemplate restTemplate;

    @Value("${availability.service.url}")
    private String availabilityServiceUrl;

    public Map<String, Object> reduceAvailability(String resourceId, int quantity) {
        String url = availabilityServiceUrl + "/availability/reduce";
        
        Map<String, Object> request = new HashMap<>();
        request.put("resourceId", resourceId);
        request.put("quantity", quantity);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
        return response.getBody();
    }
}

