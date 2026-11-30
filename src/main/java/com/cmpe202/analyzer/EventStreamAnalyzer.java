package com.cmpe202.analyzer;

import com.cmpe202.analyzer.aggregator.AccessRecordAggregator;
import com.cmpe202.analyzer.aggregator.DeviceEventAggregator;
import com.cmpe202.analyzer.aggregator.RecordAggregator;
import com.cmpe202.analyzer.aggregator.SensorAggregator;
import com.cmpe202.analyzer.classifier.AccessRecordClassifier;
import com.cmpe202.analyzer.classifier.DeviceEventClassifier;
import com.cmpe202.analyzer.classifier.RecordClassifier;
import com.cmpe202.analyzer.classifier.SensorReadingClassifier;
import com.cmpe202.analyzer.model.EventRecord;
import com.cmpe202.analyzer.output.JsonOutputWriter;
import com.cmpe202.analyzer.output.OutputWriter;
import com.cmpe202.analyzer.parser.KeyValueLineParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class EventStreamAnalyzer {
    private final KeyValueLineParser parser = new KeyValueLineParser();
    private final List<RecordClassifier> classifiers = List.of(
            new SensorReadingClassifier(),
            new DeviceEventClassifier(),
            new AccessRecordClassifier());
    private final List<RecordAggregator> aggregators = List.of(
            new SensorAggregator(),
            new DeviceEventAggregator(),
            new AccessRecordAggregator());
    private final OutputWriter outputWriter = new JsonOutputWriter();

    public int run(String[] args) {
        Arguments arguments = parseArguments(args);
        if (arguments.error() != null) {
            System.err.println(arguments.error());
            return 1;
        }

        Path input = arguments.file();
        if (!Files.isRegularFile(input)) {
            System.err.println("Error: file does not exist: " + input);
            return 1;
        }

        try {
            for (String line : Files.readAllLines(input, StandardCharsets.UTF_8)) {
                Map<String, String> fields = parser.parse(line);
                EventRecord record = null;
                for (RecordClassifier classifier : classifiers) {
                    var classified = classifier.classify(fields);
                    if (classified.isPresent()) {
                        record = classified.orElseThrow();
                        break;
                    }
                }
                if (record == null) {
                    continue;
                }
                for (RecordAggregator aggregator : aggregators) {
                    if (aggregator.supports(record)) {
                        aggregator.accept(record);
                    }
                }
            }
        } catch (IOException exception) {
            System.err.println("Error: unable to read file: " + input);
            return 1;
        }

        try {
            for (RecordAggregator aggregator : aggregators) {
                outputWriter.write(arguments.outdir(), aggregator.outputBaseName(), aggregator.results());
            }
        } catch (RuntimeException exception) {
            System.err.println("Error: unable to write output: " + exception.getMessage());
            return 1;
        }
        return 0;
    }

    private Arguments parseArguments(String[] args) {
        String file = null;
        String outdir = ".";
        if (args == null) {
            return new Arguments(null, null, "Error: missing required argument --file <filename.txt>");
        }
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--file" -> {
                    if (i + 1 >= args.length) {
                        return new Arguments(null, null, "Error: missing value for --file");
                    }
                    file = args[++i];
                }
                case "--outdir" -> {
                    if (i + 1 >= args.length) {
                        return new Arguments(null, null, "Error: missing value for --outdir");
                    }
                    outdir = args[++i];
                }
                default -> {
                    return new Arguments(null, null, "Error: unknown argument: " + args[i]);
                }
            }
        }
        if (file == null) {
            return new Arguments(null, null, "Error: missing required argument --file <filename.txt>");
        }
        return new Arguments(Path.of(file), Path.of(outdir), null);
    }

    private record Arguments(Path file, Path outdir, String error) {
    }
}
