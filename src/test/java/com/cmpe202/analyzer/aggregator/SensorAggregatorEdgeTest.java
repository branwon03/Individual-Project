package com.cmpe202.analyzer.aggregator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cmpe202.analyzer.model.SensorReading;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SensorAggregatorEdgeTest {
    @Test
    void computesEvenMedian() {
        SensorAggregator aggregator = new SensorAggregator();
        aggregator.accept(new SensorReading("temp", 10));
        aggregator.accept(new SensorReading("temp", 20));
        Map<String, Object> sensor = (Map<String, Object>) aggregator.results().get("temp");
        assertEquals(15.0, ((Number) sensor.get("median")).doubleValue());
    }

    @Test
    void computesOddMedian() {
        SensorAggregator aggregator = new SensorAggregator();
        aggregator.accept(new SensorReading("temp", 30));
        aggregator.accept(new SensorReading("temp", 10));
        aggregator.accept(new SensorReading("temp", 20));
        Map<String, Object> sensor = (Map<String, Object>) aggregator.results().get("temp");
        assertEquals(20.0, ((Number) sensor.get("median")).doubleValue());
    }

    @Test
    void computesPopulationStandardDeviation() {
        SensorAggregator aggregator = new SensorAggregator();
        aggregator.accept(new SensorReading("temp", 18));
        aggregator.accept(new SensorReading("temp", 20));
        aggregator.accept(new SensorReading("temp", 22));
        Map<String, Object> sensor = (Map<String, Object>) aggregator.results().get("temp");
        assertEquals(1.6, sensor.get("std_dev"));
    }

    @Test
    void groupsDistinctSensorNames() {
        SensorAggregator aggregator = new SensorAggregator();
        aggregator.accept(new SensorReading("humidity", 40));
        aggregator.accept(new SensorReading("temperature", 21));
        assertEquals(2, aggregator.results().size());
    }
}
