package com.cmpe202.analyzer.parser;

import java.util.Map;

@FunctionalInterface
public interface InputParser {
    Map<String, String> parse(String line);
}
