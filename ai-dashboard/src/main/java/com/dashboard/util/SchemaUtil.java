package com.dashboard.util;

import java.util.*;

public class SchemaUtil {

    public static String generateSchema(List<Map<String, String>> data) {

        if (data == null || data.isEmpty()) return "";

        Map<String, String> firstRow = data.get(0);

        StringBuilder schema = new StringBuilder();

        for (String key : firstRow.keySet()) {

            String value = firstRow.get(key);

            if (value != null && value.matches("-?\\d+(\\.\\d+)?")) {
                schema.append(key).append(": number\n");
            } else {
                schema.append(key).append(": string\n");
            }
        }

        return schema.toString();
    }
}