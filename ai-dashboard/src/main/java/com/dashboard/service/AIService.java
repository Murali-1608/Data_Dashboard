package com.dashboard.service;

import dev.langchain4j.model.ollama.OllamaChatModel;
import org.springframework.stereotype.Service;

@Service
public class AIService {

    private final OllamaChatModel model;

    public AIService() {
        this.model = OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName("phi3") // fast model
                .timeout(java.time.Duration.ofMinutes(2))
                .build();
    }

    // ✅ MAIN METHOD
    public String askAI(String schema, String sampleData, String question) {

        String prompt = """
You are a professional data analyst and strict JSON generator.

Your task is to analyze a dataset and answer the user’s question using ONLY the provided data.

----------------------
INPUT CONTEXT
----------------------
Schema:
%s

Sample Data:
%s

User Question:
%s

----------------------
INSTRUCTIONS
----------------------

1. Understand the dataset structure from the schema and sample data.

2. Identify:
   - One suitable column for labels (categorical, date, or identifier)
   - One or more numeric columns for datasets

3. Follow these STRICT rules:
   - Use ONLY the provided data (no assumptions or fake values)
   - Do NOT invent new columns
   - Do NOT rename columns
   - Do NOT skip rows unless necessary

4. DATA ALIGNMENT RULES:
   - Each label must correspond to exactly one row
   - All dataset arrays MUST have the same length as labels
   - NEVER return mismatched lengths

5. MULTI-COLUMN RULE:
   - If multiple relevant numeric columns exist, include ALL as separate datasets

6. LABEL RULE:
   - Labels must be meaningful (date, name, ID, category)
   - NEVER use numeric columns as labels

7. OUTPUT RULES:
   - Return ONLY valid JSON
   - No explanation, no comments, no extra text
   - All strings MUST use double quotes
   - Ensure valid JSON syntax

----------------------
OUTPUT FORMAT (STRICT)
----------------------

{
  "summary": "Brief explanation of the result",
  "chartData": {
    "labels": ["label1", "label2", "..."],
    "datasets": [
      {
        "label": "column_name",
        "data": [value1, value2, "..."]
      }
    ]
  }
}

----------------------
IMPORTANT
----------------------
- Do NOT return any other structure
- Do NOT include additional keys
- Do NOT include comments
- Ensure labels and datasets lengths match exactly
""".formatted(schema, sampleData, question);

        String response = model.generate(prompt);

        System.out.println("RAW AI RESPONSE:\n" + response);

        return cleanResponse(response);
    }

    // ✅ CLEAN RESPONSE METHOD (FULLY FIXED)
    private String cleanResponse(String response) {

        if (response == null) return fallbackJson();

        // Remove markdown
        response = response.replace("```json", "")
                .replace("```", "")
                .trim();

        // Remove comments
        response = response.replaceAll("//.*", "");

        // Fix trailing commas
        response = response.replaceAll(",\\s*}", "}");
        response = response.replaceAll(",\\s*]", "]");

        // Fix unquoted keys
        response = response.replaceAll("([\\{,]\\s*)([A-Za-z0-9_]+)(\\s*:)", "$1\"$2\"$3");

        // Extract JSON only
        int start = response.indexOf("{");
        int end = response.lastIndexOf("}");

        if (start != -1 && end != -1 && end > start) {
            return response.substring(start, end + 1).trim();
        }

        return fallbackJson();
    }

    // ✅ FALLBACK METHOD
    private String fallbackJson() {
        return """
{
  "summary": "Unable to process data",
  "chartData": {
    "labels": ["Error"],
    "datasets": [{
      "label": "Error",
      "data": [0]
    }]
  }
}
""";
    }
}