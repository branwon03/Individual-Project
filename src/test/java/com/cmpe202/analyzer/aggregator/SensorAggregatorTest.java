package com.cmpe202.analyzer.aggregator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cmpe202.analyzer.model.SensorReading;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SensorAggregatorTest {
    @Test
    void calculatesAverage() {
        SensorAggregator aggregator = new SensorAggregator();
        aggregator.accept(new SensorReading("temp", 10));
        aggregator.accept(new SensorReading("temp", 20));
        Map<String, Object> sensor = (Map<String, Object>) aggregator.results().get("temp");
        assertEquals(15.0, ((Number) sensor.get("average")).doubleValue());
    }
}
