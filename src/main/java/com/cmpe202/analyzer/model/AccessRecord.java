package com.cmpe202.analyzer.model;

public record AccessRecord(String user, String door, String result, int durationMs) implements EventRecord {
    public boolean granted() {
        return "GRANTED".equals(result);
    }
}
