package com.java;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

record Student(int id, String nom, String prenom) {}
record Teacher(int id, String nom, String prenom) {}
record Course(int id, String label, Teacher teacher) {}
record Exam(int id, String title, Course course, double coefficient) {}


record GradeChange(double value, Instant timestamp, String reason) {}


record Grade(int id, Student student, Exam exam, List<GradeChange> history) {


    public Optional<GradeChange> getGradeAt(Instant t) {
        return history.stream()
                .filter(change -> !change.timestamp().isAfter(t))
                .max(Comparator.comparing(GradeChange::timestamp));
    }
}

class GradeService {

    private final List<Grade> allGrades;
    private final List<Exam> allExams;

    public GradeService(List<Grade> allGrades, List<Exam> allExams) {
        this.allGrades = allGrades;
        this.allExams = allExams;
    }

    public double getExamGrade(Exam exam, Student student, Instant t) {
        return allGrades.stream()
                .filter(g -> g.student().equals(student) && g.exam().equals(exam))
                .findFirst()
                .flatMap(grade -> grade.getGradeAt(t))
                .map(GradeChange::value)
                .orElse(0.0);
    }

    public double getCourseGrade(Course course, Student student, Instant t) {
        List<Exam> courseExams = allExams.stream()
                .filter(e -> e.course().equals(course))
                .toList();

        if (courseExams.isEmpty()) {
            return 0.0;
        }

        double totalWeightedScore = 0.0;
        double totalCoefficient = 0.0;

        for (Exam exam : courseExams) {
            double grade = getExamGrade(exam, student, t);
            double coefficient = exam.coefficient();

            totalWeightedScore += grade * coefficient;
            totalCoefficient += coefficient;
        }


        if (totalCoefficient == 0) {
            return 0.0;
        }

        return totalWeightedScore / totalCoefficient;
    }
}

class GradeServiceTest {

    private GradeService gradeService;
    private Student student1;
    private Course course1;
    private Exam exam1_c1;
    private Exam exam2_c1;

    // Définition de points dans le temps pour les tests
    private static final Instant T0 = Instant.parse("2025-01-01T12:00:00Z");
    private static final Instant T1 = Instant.parse("2025-01-10T12:00:00Z");
    private static final Instant T2 = Instant.parse("2025-01-15T12:00:00Z");
    private static final Instant T3 = Instant.parse("2025-01-20T12:00:00Z");
    private static final Instant T4 = Instant.parse("2025-01-25T12:00:00Z");

    @BeforeEach
    void setUp() {
        student1 = new Student(1, "Doe", "John");
        Teacher teacher1 = new Teacher(1, "Smith", "Jane");
        course1 = new Course(1, "PROG1", teacher1);

        exam1_c1 = new Exam(1, "Midterm", course1, 2.0);
        exam2_c1 = new Exam(2, "Final", course1, 3.0);

        Grade grade_s1_e1 = new Grade(1, student1, exam1_c1, List.of(
                new GradeChange(10.0, T1, "Note initiale"),
                new GradeChange(12.0, T2, "Correction erreur de comptage")
        ));

        Grade grade_s1_e2 = new Grade(2, student1, exam2_c1, List.of(
                new GradeChange(15.0, T3, "Note initiale")
        ));

        List<Grade> allGrades = List.of(grade_s1_e1, grade_s1_e2);
        List<Exam> allExams = List.of(exam1_c1, exam2_c1);

        gradeService = new GradeService(allGrades, allExams);
    }


    @Test
    @DisplayName("getExamGrade: Doit retourner 0.0 avant la première note")
    void testGetExamGrade_BeforeGrade() {
        double grade = gradeService.getExamGrade(exam1_c1, student1, T0);
        assertEquals(0.0, grade, "La note doit être 0.0 avant T1");
    }

    @Test
    @DisplayName("getExamGrade: Doit retourner la première note à l'instant T1")
    void testGetExamGrade_AfterFirstGrade() {
        double grade = gradeService.getExamGrade(exam1_c1, student1, T1);
        assertEquals(10.0, grade, "La note doit être 10.0 à T1");
    }

    @Test
    @DisplayName("getExamGrade: Doit garder la première note entre T1 et T2")
    void testGetExamGrade_BetweenGrades() {
        Instant T1_plus_one_day = T1.plusSeconds(86400);
        double grade = gradeService.getExamGrade(exam1_c1, student1, T1_plus_one_day);
        assertEquals(10.0, grade, "La note doit rester 10.0 avant la correction");
    }

    @Test
    @DisplayName("getExamGrade: Doit retourner la note corrigée à l'instant T2")
    void testGetExamGrade_AfterRegrade() {
        double grade = gradeService.getExamGrade(exam1_c1, student1, T2);
        assertEquals(12.0, grade, "La note doit être 12.0 à T2 (après correction)");
    }

    @Test
    @DisplayName("getExamGrade: Doit garder la note corrigée bien après T2")
    void testGetExamGrade_LongAfterRegrade() {
        double grade = gradeService.getExamGrade(exam1_c1, student1, T4);
        assertEquals(12.0, grade, "La note doit rester 12.0 longtemps après T2");
    }


    @Test
    @DisplayName("getCourseGrade: Doit retourner 0.0 avant toute note")
    void testGetCourseGrade_BeforeGrades() {
        double courseGrade = gradeService.getCourseGrade(course1, student1, T0);
        assertEquals(0.0, courseGrade, "La moyenne du cours doit être 0.0 avant T1");
    }

    @Test
    @DisplayName("getCourseGrade: Doit calculer la moyenne après le premier examen")
    void testGetCourseGrade_AfterFirstExam() {
        double courseGrade = gradeService.getCourseGrade(course1, student1, T1);
        assertEquals(4.0, courseGrade, "La moyenne doit être (10*2 + 0*3) / 5");
    }

    @Test
    @DisplayName("getCourseGrade: Doit recalculer après la correction du premier examen")
    void testGetCourseGrade_AfterRegrade() {
        double courseGrade = gradeService.getCourseGrade(course1, student1, T2);
        assertEquals(4.8, courseGrade, "La moyenne doit être (12*2 + 0*3) / 5");
    }

    @Test
    @DisplayName("getCourseGrade: Doit calculer la moyenne finale après le second examen")
    void testGetCourseGrade_AfterSecondExam() {
        double courseGrade = gradeService.getCourseGrade(course1, student1, T3);
        assertEquals(13.8, courseGrade, "La moyenne doit être (12*2 + 15*3) / 5");
    }

    @Test
    @DisplayName("getCourseGrade: Doit garder la moyenne finale bien après les notes")
    void testGetCourseGrade_LongAfter() {
        double courseGrade = gradeService.getCourseGrade(course1, student1, T4);
        assertEquals(13.8, courseGrade, "La moyenne doit rester 13.8");
    }
}