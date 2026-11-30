package com.cmpe202.analyzer.classifier;

import com.cmpe202.analyzer.model.DeviceEvent;
import com.cmpe202.analyzer.model.EventRecord;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class DeviceEventClassifier implements RecordClassifier {
    private static final Set<String> SEVERITIES =
            Set.of("CRITICAL", "ERROR", "WARN", "INFO");

    @Override
    public Optional<EventRecord> classify(Map<String, String> fields) {
        if (fields.containsKey("device") && fields.containsKey("severity")
                && SEVERITIES.contains(fields.get("severity"))) {
            return Optional.of(new DeviceEvent(fields.get("device"), fields.get("severity")));
        }
        return Optional.empty();
    }
}
