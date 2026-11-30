package com.cmpe202.analyzer.aggregator;

import com.cmpe202.analyzer.model.DeviceEvent;
import com.cmpe202.analyzer.model.EventRecord;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

public class DeviceEventAggregator implements RecordAggregator {
    private final Map<String, Integer> severityCounts = new LinkedHashMap<>();
    private final Map<String, Map<String, Integer>> deviceSeverities = new LinkedHashMap<>();

    @Override
    public boolean supports(EventRecord record) {
        return record instanceof DeviceEvent;
    }

    @Override
    public void accept(EventRecord record) {
        if (record instanceof DeviceEvent event) {
            severityCounts.merge(event.severity(), 1, Integer::sum);
            deviceSeverities.computeIfAbsent(event.device(), ignored -> new LinkedHashMap<>())
                    .merge(event.severity(), 1, Integer::sum);
        }
    }

    @Override
    public Map<String, Object> results() {
        Map<String, Object> devices = new LinkedHashMap<>();
        if (deviceSeverities.isEmpty()) {
            return devices;
        }
        Map<String, Integer> bySeverity = new LinkedHashMap<>();
        for (String severity : new String[]{"CRITICAL", "ERROR", "WARN", "INFO"}) {
            bySeverity.put(severity, severityCounts.getOrDefault(severity, 0));
        }
        Map<String, Object> byDevice = new LinkedHashMap<>();
        for (var entry : deviceSeverities.entrySet()) {
            Map<String, Integer> counts = entry.getValue();
            int total = counts.values().stream().mapToInt(Integer::intValue).sum();
            String mostFrequent = mostFrequent(counts);
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("total", total);
            stats.put("most_frequent_severity", mostFrequent);
            byDevice.put(entry.getKey(), stats);
        }
        devices.put("by_severity", bySeverity);
        devices.put("by_device", byDevice);
        return devices;
    }

    @Override
    public String outputBaseName() {
        return "devices";
    }

    private String mostFrequent(Map<String, Integer> counts) {
        String[] order = {"CRITICAL", "ERROR", "WARN", "INFO"};
        String selected = order[order.length - 1];
        int highest = -1;
        for (String severity : order) {
            int count = counts.getOrDefault(severity, 0);
            if (count > highest) {
                highest = count;
                selected = severity;
            }
        }
        return selected;
    }
}
