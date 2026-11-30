package com.cmpe202.analyzer.output;

import java.nio.file.Path;
import java.util.Map;

public interface OutputWriter {
    void write(Path outputDirectory, String baseName, Map<String, Object> data);
}
