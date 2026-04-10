package com.dashboard.util;

import java.util.*;

public class DataUtil {

    public static String getSampleData(List<Map<String, String>> data) {

        StringBuilder sample = new StringBuilder();

        // 🔥 LIMIT REDUCED FOR SPEED
        int limit = Math.min(data.size(), 2);

        for (int i = 0; i < limit; i++) {

            Map<String, String> row = data.get(i);

            // 🔥 CLEAN FORMAT (FASTER FOR AI)
            sample.append(String.join(", ", row.values())).append("\n");
        }

        return sample.toString();
    }
}