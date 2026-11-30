package com.cmpe202.analyzer.classifier;

import com.cmpe202.analyzer.model.AccessRecord;
import com.cmpe202.analyzer.model.EventRecord;
import java.util.Map;
import java.util.Optional;

public class AccessRecordClassifier implements RecordClassifier {
    @Override
    public Optional<EventRecord> classify(Map<String, String> fields) {
        if (!fields.containsKey("user") || !fields.containsKey("door")
                || !fields.containsKey("result") || !fields.containsKey("duration_ms")) {
            return Optional.empty();
        }
        String result = fields.get("result");
        if (!result.equals("GRANTED") && !result.equals("DENIED")) {
            return Optional.empty();
        }
        try {
            return Optional.of(new AccessRecord(
                    fields.get("user"),
                    fields.get("door"),
                    result,
                    Integer.parseInt(fields.get("duration_ms"))));
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
    }
}
