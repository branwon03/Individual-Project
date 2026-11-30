package com.cmpe202.analyzer.aggregator;

import com.cmpe202.analyzer.model.EventRecord;
import com.cmpe202.analyzer.model.SensorReading;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SensorAggregator implements RecordAggregator {
    private final Map<String, List<Double>> readings = new LinkedHashMap<>();

    @Override
    public boolean supports(EventRecord record) {
        return record instanceof SensorReading;
    }

    @Override
    public void accept(EventRecord record) {
        if (record instanceof SensorReading reading) {
            readings.computeIfAbsent(reading.sensor(), ignored -> new ArrayList<>())
                    .add(reading.reading());
        }
    }

    @Override
    public Map<String, Object> results() {
        Map<String, Object> sensors = new LinkedHashMap<>();
        for (var entry : readings.entrySet()) {
            List<Double> values = new ArrayList<>(entry.getValue());
            Collections.sort(values);
            int count = values.size();
            double sum = values.stream().mapToDouble(Double::doubleValue).sum();
            double average = sum / count;
            double variance = values.stream()
                    .mapToDouble(value -> Math.pow(value - average, 2))
                    .average().orElse(0.0);
            double median = count % 2 == 1
                    ? values.get(count / 2)
                    : (values.get(count / 2 - 1) + values.get(count / 2)) / 2.0;

            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("count", count);
            stats.put("minimum", decimal(values.get(0)));
            stats.put("median", decimal(median));
            stats.put("average", decimal(average));
            stats.put("maximum", decimal(values.get(count - 1)));
            stats.put("std_dev", decimal(Math.sqrt(variance)));
            sensors.put(entry.getKey(), stats);
        }
        return sensors;
    }

    @Override
    public String outputBaseName() {
        return "sensors";
    }

    static Object decimal(double value) {
        double rounded = Math.round(value * 10.0) / 10.0;
        if (rounded == Math.floor(rounded)) {
            return (int) rounded;
        }
        return rounded;
    }
}
