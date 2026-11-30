package com.cmpe202.analyzer.classifier;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.cmpe202.analyzer.model.SensorReading;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RecordClassifierTest {
    @Test
    void classifiesSensorReading() {
        assertInstanceOf(
                SensorReading.class,
                new SensorReadingClassifier()
                        .classify(Map.of("sensor", "temp", "reading", "20"))
                        .orElseThrow());
    }
}
