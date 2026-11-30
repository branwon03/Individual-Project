package com.cmpe202.analyzer.model;

public record DeviceEvent(String device, String severity) implements EventRecord {
}
