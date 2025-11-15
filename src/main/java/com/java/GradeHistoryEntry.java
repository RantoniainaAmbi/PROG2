package com.java;

import java.time.Instant;

public class GradeHistoryEntry {
    private double value;
    private String reason;
    private Instant timestamp;

    public GradeHistoryEntry(double value, String reason, Instant timestamp) {
        this.value = value;
        this.reason = reason;
        this.timestamp = timestamp;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public double getValue() {
        return value;
    }
}
