package com.java;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class GradeService {

    private List<Grade> allGrades;

    public GradeService(List<Grade> allGrades) {
        this.allGrades = allGrades;
    }

    public double getExamGrade(Exam exam, Student student, Instant t) {
        return allGrades.stream()
                .filter(g -> g.getExam().equals(exam) && g.getStudent().equals(student))
                .findFirst()
                .map(g -> g.getValueAt(t))
                .orElse(0.0);
    }

    public double getCourseGrade(Course course, Student student, Instant t) {
        List<Grade> courseGrades = allGrades.stream()
                .filter(g -> g.getExam().getCourse().equals(course)
                        && g.getStudent().equals(student))
                .collect(Collectors.toList());

        double sumWeighted = 0;
        double sumCoeff = 0;

        for (Grade grade : courseGrades) {
            double value = grade.getValueAt(t);
            double coeff = grade.getExam().getCoefficient();
            sumWeighted += value * coeff;
            sumCoeff += coeff;
        }

        return sumCoeff == 0 ? 0 : sumWeighted / sumCoeff;
    }
}

