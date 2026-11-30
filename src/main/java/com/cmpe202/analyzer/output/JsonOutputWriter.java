package com.cmpe202.analyzer.output;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class JsonOutputWriter implements OutputWriter {
    @Override
    public void write(Path outputDirectory, String baseName, Map<String, Object> data) {
        try {
            Files.createDirectories(outputDirectory);
            Files.writeString(
                    outputDirectory.resolve(baseName + ".json"),
                    serialize(data, 0),
                    StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to write JSON output", exception);
        }
    }

    private String serialize(Object value, int level) {
        if (value == null) return "null";
        if (value instanceof String text) return "\"" + escape(text) + "\"";
        if (value instanceof Number number) return number.toString();
        if (value instanceof Boolean bool) return bool.toString();
        if (value instanceof List<?> list) return serializeList(list, level);
        if (value instanceof Map<?, ?> map) return serializeMap(map, level);
        return "\"" + escape(value.toString()) + "\"";
    }

    private String serializeMap(Map<?, ?> map, int level) {
        if (map.isEmpty()) return "{}";
        String indent = " ".repeat((level + 1) * 2);
        String closingIndent = " ".repeat(level * 2);
        StringBuilder json = new StringBuilder("{\n");
        int index = 0;
        for (var entry : map.entrySet()) {
            json.append(indent)
                    .append('"').append(escape(entry.getKey().toString())).append("\": ")
                    .append(serialize(entry.getValue(), level + 1));
            if (++index < map.size()) json.append(',');
            json.append('\n');
        }
        return json.append(closingIndent).append('}').toString();
    }

    private String serializeList(List<?> list, int level) {
        if (list.isEmpty()) return "[]";
        String indent = " ".repeat((level + 1) * 2);
        String closingIndent = " ".repeat(level * 2);
        StringBuilder json = new StringBuilder("[\n");
        for (int i = 0; i < list.size(); i++) {
            json.append(indent).append(serialize(list.get(i), level + 1));
            if (i + 1 < list.size()) json.append(',');
            json.append('\n');
        }
        return json.append(closingIndent).append(']').toString();
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
