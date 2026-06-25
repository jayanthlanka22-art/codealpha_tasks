package com.gradetracker.service;

import com.gradetracker.model.Student;
import com.gradetracker.util.InputValidator;

import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;

/**
 * Stateless service for class CGPA statistics using the Java Streams API.
 * All calculations operate on the 10-point CGPA scale.
 */
public final class GradeStatisticsService {

    private GradeStatisticsService() {
        // Utility class — prevent instantiation.
    }

    /**
     * Computes the class average CGPA.
     */
    public static double calculateAverage(List<Student> students) {
        // Stream over CGPA values, reduce to a single average.
        OptionalDouble average = students.stream()
                .mapToDouble(Student::getCgpa)
                .average();
        return average.orElse(0.0);
    }

    /**
     * Returns the highest CGPA in the class.
     */
    public static double calculateHighest(List<Student> students) {
        // Stream over CGPA values and select the maximum.
        return students.stream()
                .mapToDouble(Student::getCgpa)
                .max()
                .orElse(0.0);
    }

    /**
     * Returns the lowest CGPA in the class.
     */
    public static double calculateLowest(List<Student> students) {
        // Stream over CGPA values and select the minimum.
        return students.stream()
                .mapToDouble(Student::getCgpa)
                .min()
                .orElse(0.0);
    }

    /**
     * Returns the top-performing student (highest CGPA), if any.
     */
    public static Student findTopStudent(List<Student> students) {
        return students.stream()
                .max(Comparator.comparingDouble(Student::getCgpa))
                .orElse(null);
    }

    /**
     * Returns the student with the lowest CGPA, if any.
     */
    public static Student findLowestStudent(List<Student> students) {
        return students.stream()
                .min(Comparator.comparingDouble(Student::getCgpa))
                .orElse(null);
    }

    /**
     * Counts students who have passed (CGPA ≥ 4.0).
     */
    public static long countPassed(List<Student> students) {
        return students.stream()
                .filter(s -> s.getCgpa() >= InputValidator.PASSING_CGPA)
                .count();
    }
}
