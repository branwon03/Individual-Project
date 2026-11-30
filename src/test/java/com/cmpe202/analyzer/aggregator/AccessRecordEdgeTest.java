package com.cmpe202.analyzer.aggregator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cmpe202.analyzer.model.AccessRecord;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AccessRecordEdgeTest {
    @Test
    void flagsUsersAtThreeDeniedAttempts() {
        AccessRecordAggregator aggregator = new AccessRecordAggregator();
        aggregator.accept(new AccessRecord("alice", "door-A", "DENIED", 10));
        aggregator.accept(new AccessRecord("alice", "door-A", "DENIED", 20));
        aggregator.accept(new AccessRecord("alice", "door-A", "DENIED", 30));
        Map<String, Object> door = (Map<String, Object>) aggregator.results().get("door-A");
        assertEquals(List.of("alice"), door.get("flagged_users"));
    }

    @Test
    void doesNotFlagUserBelowThreeDeniedAttempts() {
        AccessRecordAggregator aggregator = new AccessRecordAggregator();
        aggregator.accept(new AccessRecord("bob", "door-A", "DENIED", 10));
        aggregator.accept(new AccessRecord("bob", "door-A", "DENIED", 20));
        Map<String, Object> door = (Map<String, Object>) aggregator.results().get("door-A");
        assertTrue(((List<?>) door.get("flagged_users")).isEmpty());
    }

    @Test
    void usesNearestRankPercentiles() {
        AccessRecordAggregator aggregator = new AccessRecordAggregator();
        aggregator.accept(new AccessRecord("u", "door-A", "GRANTED", 10));
        aggregator.accept(new AccessRecord("u", "door-A", "GRANTED", 20));
        aggregator.accept(new AccessRecord("u", "door-A", "GRANTED", 30));
        Map<String, Object> door = (Map<String, Object>) aggregator.results().get("door-A");
        Map<String, Object> times = (Map<String, Object>) door.get("decision_times");
        assertEquals(20, times.get("50_percentile"));
        assertEquals(30, times.get("90_percentile"));
        assertEquals(30, times.get("99_percentile"));
    }
}
