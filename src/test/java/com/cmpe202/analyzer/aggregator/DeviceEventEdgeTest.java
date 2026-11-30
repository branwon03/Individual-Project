package com.cmpe202.analyzer.aggregator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cmpe202.analyzer.model.DeviceEvent;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DeviceEventEdgeTest {
    @Test
    void countsSeverityLevels() {
        DeviceEventAggregator aggregator = new DeviceEventAggregator();
        aggregator.accept(new DeviceEvent("d", "ERROR"));
        aggregator.accept(new DeviceEvent("d", "ERROR"));
        Map<String, Object> result = aggregator.results();
        Map<String, Integer> severities = (Map<String, Integer>) result.get("by_severity");
        assertEquals(2, severities.get("ERROR"));
    }

    @Test
    void breaksSeverityTieByHighestSeverity() {
        DeviceEventAggregator aggregator = new DeviceEventAggregator();
        aggregator.accept(new DeviceEvent("d", "INFO"));
        aggregator.accept(new DeviceEvent("d", "WARN"));
        Map<String, Object> result = aggregator.results();
        Map<String, Object> devices = (Map<String, Object>) result.get("by_device");
        Map<String, Object> d = (Map<String, Object>) devices.get("d");
        assertEquals("WARN", d.get("most_frequent_severity"));
    }

    @Test
    void returnsEmptyObjectWithoutEvents() {
        assertEquals(Map.of(), new DeviceEventAggregator().results());
    }
}
