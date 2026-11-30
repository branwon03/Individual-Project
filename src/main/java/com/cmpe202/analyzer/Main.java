package com.cmpe202.analyzer;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        int exitCode = new EventStreamAnalyzer().run(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}
