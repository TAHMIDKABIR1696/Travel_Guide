package com.example.traveler;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads CSV files.
 * Handles the hidden BOM character at the start and "quoted, text".
 * Limitation: every record must be on a single line.
 */
public class CsvReader {

    /**
     * Reads a UTF-8 CSV into rows. Each row is a Map: column name -> value.
     * (Used by the attractions data.)
     */
    public static List<Map<String, String>> read(InputStream inputStream) throws IOException {
        List<Map<String, String>> rows = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            String headerLine = reader.readLine();
            if (headerLine == null) return rows;
            if (headerLine.startsWith("\uFEFF")) {
                headerLine = headerLine.substring(1);
            }
            List<String> columnNames = splitLine(headerLine);

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                List<String> values = splitLine(line);
                Map<String, String> row = new HashMap<>();
                for (int i = 0; i < columnNames.size(); i++) {
                    String value = i < values.size() ? values.get(i).trim() : "";
                    row.put(columnNames.get(i), value);
                }
                rows.add(row);
            }
        }
        return rows;
    }

    /**
     * Reads a CSV into raw rows: the first row is the header, every row is a list of fields.
     * The file may be UTF-8 or Windows-1252 (the encoding is detected automatically).
     * (Used by the hotel data.)
     */
    public static List<List<String>> readRows(InputStream inputStream) throws IOException {
        List<List<String>> rows = new ArrayList<>();

        String text = decode(readAllBytes(inputStream));
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }

        try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                rows.add(splitLine(line));
            }
        }
        return rows;
    }

    // ---------- Inside ----------

    private static byte[] readAllBytes(InputStream inputStream) throws IOException {
        try (InputStream in = inputStream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) != -1) {
                out.write(buffer, 0, count);
            }
            return out.toByteArray();
        }
    }

    // Tries UTF-8 first. If the bytes are not valid UTF-8, the file is read as Windows-1252.
    private static String decode(byte[] bytes) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, Charset.forName("windows-1252"));
        }
    }

    private static List<String> splitLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (insideQuotes) {
                if (c == '"') {
                    boolean doubledQuote = i + 1 < line.length() && line.charAt(i + 1) == '"';
                    if (doubledQuote) {
                        current.append('"');
                        i++;
                    } else {
                        insideQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                insideQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}