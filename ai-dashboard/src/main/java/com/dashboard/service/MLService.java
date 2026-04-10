package com.dashboard.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class MLService {

    public List<Double> getPrediction(List<Map<String, String>> data) {

        RestTemplate restTemplate = new RestTemplate();

        List<Double> values = new ArrayList<>();

        for (Map<String, String> row : data) {
            try {
                values.add(Double.parseDouble(row.get("Sales"))); // change column if needed
            } catch (Exception ignored) {}
        }

        Map<String, Object> request = new HashMap<>();
        request.put("data", values);

        String url = "http://localhost:5000/predict";

        Map response = restTemplate.postForObject(url, request, Map.class);

        return (List<Double>) response.get("predictions");
    }
}