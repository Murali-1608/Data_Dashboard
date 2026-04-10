package com.dashboard.util;

import org.apache.commons.csv.*;
import java.io.*;
import java.util.*;

public class CSVHelper {

    public static List<Map<String, String>> parseCSV(InputStream is) throws IOException {

        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader());

        List<Map<String, String>> data = new ArrayList<>();

        for (CSVRecord record : csvParser) {

            Map<String, String> row = new HashMap<>();

            for (String header : csvParser.getHeaderNames()) {
                row.put(header, record.get(header).trim());
            }

            data.add(row);
        }

        return data;
    }
}