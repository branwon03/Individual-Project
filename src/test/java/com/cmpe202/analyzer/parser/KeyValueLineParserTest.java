package com.cmpe202.analyzer.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;

class KeyValueLineParserTest {
    @Test
    void parsesQuotedValues() {
        Map<String, String> fields = new KeyValueLineParser()
                .parse("sensor=\"room temperature\" reading=21.5");
        assertEquals("room temperature", fields.get("sensor"));
        assertEquals("21.5", fields.get("reading"));
    }

    @Test
    void parsesUnquotedValues() {
        assertEquals("30", new KeyValueLineParser()
                .parse("duration_ms=30").get("duration_ms"));
    }

    @Test
    void ignoresMalformedCorruptedText() {
        Map<String, String> fields = new KeyValueLineParser()
                .parse("###CORRUPTED LINE### !!!");
        assertEquals(Map.of(), fields);
    }

    @Test
    void parsesExtraKeysAndTimestamp() {
        Map<String, String> fields = new KeyValueLineParser()
                .parse("ts=2024-05-10T08:00:00Z sensor=temp reading=20 code=E1");
        assertEquals("2024-05-10T08:00:00Z", fields.get("ts"));
        assertEquals("E1", fields.get("code"));
    }
}
