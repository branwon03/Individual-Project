package com.cmpe202.analyzer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EventStreamAnalyzerIntegrationTest {
    @TempDir
    Path tempDir;

    @Test
    void canConstructAnalyzer() {
        assertDoesNotThrow(EventStreamAnalyzer::new);
    }

    @Test
    void processesInputAndCreatesAllOutputFiles() throws Exception {
        Path input = tempDir.resolve("events.txt");
        Files.writeString(input,
                "ts=1 sensor=temperature reading=20\n"
                + "ts=2 severity=ERROR device=door\n"
                + "ts=3 user=u door=d result=GRANTED duration_ms=12\n",
                StandardCharsets.UTF_8);
        Path output = tempDir.resolve("output");

        assertEquals(0, new EventStreamAnalyzer()
                .run(new String[]{"--file", input.toString(), "--outdir", output.toString()}));
        assertTrue(Files.isRegularFile(output.resolve("sensors.json")));
        assertTrue(Files.isRegularFile(output.resolve("devices.json")));
        assertTrue(Files.isRegularFile(output.resolve("access.json")));
    }

    @Test
    void createsEmptyJsonObjectsForNoMatchingRecords() throws Exception {
        Path input = tempDir.resolve("empty.txt");
        Files.writeString(input, "ts=1 ###CORRUPTED###\n", StandardCharsets.UTF_8);
        Path output = tempDir.resolve("empty-output");

        assertEquals(0, new EventStreamAnalyzer()
                .run(new String[]{"--file", input.toString(), "--outdir", output.toString()}));
        assertEquals("{}", Files.readString(output.resolve("sensors.json")).trim());
        assertEquals("{}", Files.readString(output.resolve("devices.json")).trim());
        assertEquals("{}", Files.readString(output.resolve("access.json")).trim());
    }

    @Test
    void missingFileReturnsNonzeroExitCode() {
        assertEquals(1, new EventStreamAnalyzer()
                .run(new String[]{"--file", tempDir.resolve("missing.txt").toString()}));
    }

    @Test
    void missingFileArgumentReturnsNonzeroExitCode() {
        assertEquals(1, new EventStreamAnalyzer().run(new String[0]));
    }
}
