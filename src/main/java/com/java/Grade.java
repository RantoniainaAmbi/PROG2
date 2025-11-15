package com.java;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Grade {
    private Student student;
    private Exam exam;
    private List<GradeHistoryEntry> history = new ArrayList<>();

    public Grade(Student student, Exam exam, double initialValue, String reason, Instant timestamp) {
        this.student = student;
        this.exam = exam;
        history.add(new GradeHistoryEntry(initialValue, reason, timestamp));
    }

    public void addChange(double value, String reason, Instant timestamp) {
        history.add(new GradeHistoryEntry(value, reason, timestamp));
    }

    public double getValueAt(Instant t) {
        GradeHistoryEntry latest = null;
        for (GradeHistoryEntry entry : history) {
            if (!entry.getTimestamp().isAfter(t)) {
                if (latest == null || entry.getTimestamp().isAfter(latest.getTimestamp())) {
                    latest = entry;
                }
            }
        }
        return latest != null ? latest.getValue() : 0;
    }

    public Exam getExam() {
        return exam;
    }

    public Student getStudent() {
        return student;
    }
}
