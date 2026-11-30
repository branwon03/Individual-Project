package com.cmpe202.analyzer.parser;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class KeyValueLineParser implements InputParser {
    private static final Pattern FIELD_PATTERN =
            Pattern.compile("(\\w+)=(?:\"([^\"]*)\"|(\\S+))");

    @Override
    public Map<String, String> parse(String line) {
        Map<String, String> fields = new LinkedHashMap<>();
        if (line == null || line.isBlank()) {
            return fields;
        }

        Matcher matcher = FIELD_PATTERN.matcher(line);
        while (matcher.find()) {
            String value = matcher.group(2);
            if (value == null) value = matcher.group(3);
            fields.put(matcher.group(1), value);
        }
        return fields;
    }
}
