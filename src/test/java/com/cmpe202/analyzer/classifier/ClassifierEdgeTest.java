package com.cmpe202.analyzer.classifier;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ClassifierEdgeTest {
    @Test
    void rejectsInvalidSensorReading() {
        assertTrue(new SensorReadingClassifier()
                .classify(Map.of("sensor", "temp", "reading", "abc")).isEmpty());
    }

    @Test
    void rejectsInvalidSeverity() {
        assertTrue(new DeviceEventClassifier()
                .classify(Map.of("device", "d", "severity", "UNKNOWN")).isEmpty());
    }

    @Test
    void rejectsInvalidAccessResult() {
        assertTrue(new AccessRecordClassifier()
                .classify(Map.of("user", "u", "door", "d", "result", "OTHER", "duration_ms", "10")).isEmpty());
    }

    @Test
    void rejectsInvalidAccessDuration() {
        assertTrue(new AccessRecordClassifier()
                .classify(Map.of("user", "u", "door", "d", "result", "GRANTED", "duration_ms", "ten")).isEmpty());
    }
}
