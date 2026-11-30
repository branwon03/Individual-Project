package com.cmpe202.analyzer.model;

public record SensorReading(String sensor, double reading) implements EventRecord {
}
