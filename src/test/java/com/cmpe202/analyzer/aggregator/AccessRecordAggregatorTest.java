package com.cmpe202.analyzer.aggregator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cmpe202.analyzer.model.AccessRecord;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AccessRecordAggregatorTest {
    @Test
    void countsGrantedAccess() {
        AccessRecordAggregator aggregator = new AccessRecordAggregator();
        aggregator.accept(new AccessRecord("alice", "front", "GRANTED", 12));
        Map<String, Object> door = (Map<String, Object>) aggregator.results().get("front");
        Map<String, Object> results = (Map<String, Object>) door.get("results");
        assertEquals(1, results.get("GRANTED"));
    }
}
