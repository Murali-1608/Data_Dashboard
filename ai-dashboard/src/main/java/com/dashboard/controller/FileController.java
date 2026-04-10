package com.dashboard.controller;

import com.dashboard.service.AIService;
import com.dashboard.util.CSVHelper;
import com.dashboard.util.SchemaUtil;
import com.dashboard.util.DataUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api")
public class FileController {

    private List<Map<String, String>> storedData = new ArrayList<>();

    @Autowired
    private AIService aiService;

    @PostMapping("/upload")
    public String uploadCSV(@RequestParam("file") MultipartFile file) {

        try {
            storedData = CSVHelper.parseCSV(file.getInputStream());
            return "File uploaded successfully! Rows: " + storedData.size();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @GetMapping("/data")
    public List<Map<String, String>> getData() {
        return storedData;
    }

    @PostMapping("/ask")
    public Map<String, Object> askQuestion(@RequestParam String question) {

        Map<String, Object> finalResponse = new HashMap<>();

        try {
            // 🔴 SAFETY CHECK
            if (storedData == null || storedData.isEmpty()) {
                return Map.of("error", "No CSV uploaded. Please upload file first.");
            }

            String schema = SchemaUtil.generateSchema(storedData);
            String sampleData = DataUtil.getSampleData(storedData);

            String aiResponse = aiService.askAI(schema, sampleData, question);

            System.out.println("CLEANED AI RESPONSE:\n" + aiResponse);

            com.fasterxml.jackson.databind.ObjectMapper mapper =
                    new com.fasterxml.jackson.databind.ObjectMapper();

            Map<String, Object> parsed =
                    mapper.readValue(aiResponse, Map.class);

            finalResponse.putAll(parsed);

        } catch (Exception e) {

            e.printStackTrace();

            // ✅ SAFE FALLBACK RESPONSE (NO CRASH)
            finalResponse.put("summary", "Unable to process request");

            finalResponse.put("chartData", Map.of(
                    "labels", List.of("Error"),
                    "datasets", List.of(
                            Map.of("label", "Error", "data", List.of(0))
                    )
            ));
        }

        return finalResponse;
    }
}