package com.cmpe202.analyzer.aggregator;

import com.cmpe202.analyzer.model.EventRecord;
import java.util.Map;

public interface RecordAggregator {
    boolean supports(EventRecord record);
    void accept(EventRecord record);
    Map<String, Object> results();
    String outputBaseName();
}
