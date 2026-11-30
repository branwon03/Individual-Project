package com.cmpe202.analyzer.classifier;

import com.cmpe202.analyzer.model.EventRecord;
import com.cmpe202.analyzer.model.SensorReading;
import java.util.Map;
import java.util.Optional;

public class SensorReadingClassifier implements RecordClassifier {
    @Override
    public Optional<EventRecord> classify(Map<String, String> fields) {
        if (!fields.containsKey("sensor") || !fields.containsKey("reading")) {
            return Optional.empty();
        }
        try {
            double reading = Double.parseDouble(fields.get("reading"));
            if (!Double.isFinite(reading)) return Optional.empty();
            return Optional.of(new SensorReading(
                    fields.get("sensor"),
                    reading));
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
    }
}
