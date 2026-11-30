package com.cmpe202.analyzer.aggregator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cmpe202.analyzer.model.DeviceEvent;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DeviceEventAggregatorTest {
    @Test
    void countsDeviceEvents() {
        DeviceEventAggregator aggregator = new DeviceEventAggregator();
        aggregator.accept(new DeviceEvent("camera", "WARN"));
        Map<String, Object> result = aggregator.results();
        Map<String, Object> devices = (Map<String, Object>) result.get("by_device");
        Map<String, Object> camera = (Map<String, Object>) devices.get("camera");
        assertEquals(1, camera.get("total"));
    }
}
