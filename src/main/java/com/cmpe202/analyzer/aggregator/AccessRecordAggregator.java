package com.cmpe202.analyzer.aggregator;

import com.cmpe202.analyzer.model.AccessRecord;
import com.cmpe202.analyzer.model.EventRecord;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AccessRecordAggregator implements RecordAggregator {
    private final Map<String, DoorData> doors = new LinkedHashMap<>();

    @Override
    public boolean supports(EventRecord record) {
        return record instanceof AccessRecord;
    }

    @Override
    public void accept(EventRecord record) {
        if (record instanceof AccessRecord access) {
            DoorData data = doors.computeIfAbsent(access.door(), ignored -> new DoorData());
            data.durations.add(access.durationMs());
            data.results.merge(access.result(), 1, Integer::sum);
            if ("DENIED".equals(access.result())) {
                data.deniedUsers.merge(access.user(), 1, Integer::sum);
            }
        }
    }

    @Override
    public Map<String, Object> results() {
        Map<String, Object> output = new LinkedHashMap<>();
        for (var entry : doors.entrySet()) {
            DoorData data = entry.getValue();
            List<Integer> durations = new ArrayList<>(data.durations);
            Collections.sort(durations);

            Map<String, Object> decisionTimes = new LinkedHashMap<>();
            decisionTimes.put("min", durations.get(0));
            decisionTimes.put("50_percentile", percentile(durations, 50));
            decisionTimes.put("90_percentile", percentile(durations, 90));
            decisionTimes.put("99_percentile", percentile(durations, 99));
            decisionTimes.put("max", durations.get(durations.size() - 1));

            Map<String, Object> results = new LinkedHashMap<>();
            results.put("GRANTED", data.results.getOrDefault("GRANTED", 0));
            results.put("DENIED", data.results.getOrDefault("DENIED", 0));

            List<String> flaggedUsers = new ArrayList<>();
            data.deniedUsers.entrySet().stream()
                    .filter(user -> user.getValue() >= 3)
                    .map(Map.Entry::getKey)
                    .sorted()
                    .forEach(flaggedUsers::add);

            Map<String, Object> doorOutput = new LinkedHashMap<>();
            doorOutput.put("decision_times", decisionTimes);
            doorOutput.put("results", results);
            doorOutput.put("flagged_users", flaggedUsers);
            output.put(entry.getKey(), doorOutput);
        }
        return output;
    }

    @Override
    public String outputBaseName() {
        return "access";
    }

    private int percentile(List<Integer> sorted, int percentile) {
        int index = (int) Math.ceil(percentile / 100.0 * sorted.size()) - 1;
        return sorted.get(Math.max(0, index));
    }

    private static class DoorData {
        private final List<Integer> durations = new ArrayList<>();
        private final Map<String, Integer> results = new HashMap<>();
        private final Map<String, Integer> deniedUsers = new HashMap<>();
    }
}
