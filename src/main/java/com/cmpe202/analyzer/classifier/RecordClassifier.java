package com.cmpe202.analyzer.classifier;

import com.cmpe202.analyzer.model.EventRecord;
import java.util.Map;
import java.util.Optional;

public interface RecordClassifier {
    Optional<EventRecord> classify(Map<String, String> fields);
}
