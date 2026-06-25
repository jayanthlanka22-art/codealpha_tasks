package com.gradetracker.report;

import com.gradetracker.model.Student;
import com.gradetracker.service.GradeStatisticsService;
import com.gradetracker.util.InputValidator;

import java.util.List;

/**
 * Formats and prints the final class CGPA summary report to the console.
 * Uses the 10-point CGPA scale with standard letter-grade bands.
 */
public final class GradeReportGenerator {

    private static final String SEPARATOR = "=".repeat(58);
    private static final String DASH_LINE = "-".repeat(58);

    private GradeReportGenerator() {
        // Utility class — prevent instantiation.
    }

    public static void printReport(List<Student> students) {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println("              STUDENT CGPA SUMMARY REPORT");
        System.out.println("              (10-Point CGPA Scale: 0.0 – 10.0)");
        System.out.println(SEPARATOR);

        if (students.isEmpty()) {
            System.out.println("  No students were recorded.");
            System.out.println(SEPARATOR);
            return;
        }

        System.out.printf("%-4s %-20s %8s %-18s %8s%n",
                "#", "Student Name", "CGPA", "Grade Band", "Status");
        System.out.println(DASH_LINE);

        // Iterate the ArrayList to render each enrolled student.
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            String status = InputValidator.hasPassed(student.getCgpa()) ? "Pass" : "Fail";
            System.out.printf("%-4d %-20s %8.2f %-18s %8s%n",
                    i + 1,
                    student.getName(),
                    student.getCgpa(),
                    InputValidator.getLetterGrade(student.getCgpa()),
                    status);
        }

        System.out.println(DASH_LINE);

        double average = GradeStatisticsService.calculateAverage(students);
        double highest = GradeStatisticsService.calculateHighest(students);
        double lowest = GradeStatisticsService.calculateLowest(students);
        long passedCount = GradeStatisticsService.countPassed(students);
        Student topStudent = GradeStatisticsService.findTopStudent(students);
        Student lowestStudent = GradeStatisticsService.findLowestStudent(students);

        System.out.printf("  Total Students       : %d%n", students.size());
        System.out.printf("  Passed (CGPA ≥ %.1f) : %d%n",
                InputValidator.PASSING_CGPA, passedCount);
        System.out.printf("  Class Average CGPA   : %.2f / 10%n", average);
        System.out.printf("  Highest CGPA         : %.2f / 10", highest);
        if (topStudent != null) {
            System.out.printf("  (%s)%n", topStudent.getName());
        } else {
            System.out.println();
        }
        System.out.printf("  Lowest CGPA          : %.2f / 10", lowest);
        if (lowestStudent != null) {
            System.out.printf("  (%s)%n", lowestStudent.getName());
        } else {
            System.out.println();
        }

        System.out.println(SEPARATOR);
        System.out.println("  Thank you for using Student CGPA Tracker.");
        System.out.println(SEPARATOR);
    }
}
