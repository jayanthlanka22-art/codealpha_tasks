package com.gradetracker;

import com.gradetracker.model.Student;
import com.gradetracker.report.GradeReportGenerator;
import com.gradetracker.util.InputValidator;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * Console entry point for the Student CGPA Tracker application.
 * CGPA is recorded on the 10-point scale (UGC / university standard).
 */
public class StudentGradeTrackerApp {

    private static final String MENU_SEPARATOR = "-".repeat(40);

    public static void main(String[] args) {
        // ArrayList grows dynamically as students are added during the session.
        List<Student> students = new ArrayList<>();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        printWelcome();

        while (running) {
            printMenu(students.size());
            System.out.print("Enter your choice: ");

            int choice = readMenuChoice(scanner);

            switch (choice) {
                case 1 -> addStudent(scanner, students);
                case 2 -> viewCurrentClassList(students);
                case 3 -> {
                    running = false;
                    System.out.println("\nGenerating final report...");
                }
                default -> System.out.println("\nInvalid choice. Please enter 1, 2, or 3.\n");
            }
        }

        GradeReportGenerator.printReport(students);
        scanner.close();
    }

    private static void printWelcome() {
        System.out.println();
        System.out.println("=".repeat(40));
        System.out.println("     STUDENT CGPA TRACKER");
        System.out.println("     (10-Point CGPA Scale)");
        System.out.println("=".repeat(40));
        System.out.println("  Record student CGPA (0.0–10.0)");
        System.out.println("  and view class statistics.");
        System.out.println();
    }

    private static void printMenu(int studentCount) {
        System.out.println(MENU_SEPARATOR);
        System.out.printf("  Students recorded: %d%n", studentCount);
        System.out.println(MENU_SEPARATOR);
        System.out.println("  1. Add a student");
        System.out.println("  2. View current class list");
        System.out.println("  3. Exit and view report");
        System.out.println(MENU_SEPARATOR);
    }

    /**
     * Reads and validates the menu selection; recovers gracefully on bad input.
     */
    private static int readMenuChoice(Scanner scanner) {
        try {
            return scanner.nextInt();
        } catch (InputMismatchException ex) {
            scanner.nextLine(); // Discard the invalid token from the input buffer.
            return -1;
        }
    }

    /**
     * Prompts for name and CGPA, validates both, then appends to the ArrayList.
     */
    private static void addStudent(Scanner scanner, List<Student> students) {
        System.out.println();
        scanner.nextLine(); // Consume the trailing newline after menu input.

        String name = readValidName(scanner);
        if (name == null) {
            System.out.println("  Add student cancelled.\n");
            return;
        }

        Double cgpa = readValidCgpa(scanner);
        if (cgpa == null) {
            System.out.println("  Add student cancelled.\n");
            return;
        }

        // ArrayList.add() appends the new Student to the end of the collection.
        Student student = new Student(name, cgpa);
        students.add(student);

        String status = InputValidator.hasPassed(cgpa) ? "Pass" : "Fail";
        String grade = InputValidator.getLetterGrade(cgpa);
        System.out.printf("  Added: %s (%.2f / 10) — %s — %s%n%n", name, cgpa, grade, status);
    }

    /**
     * Reads a non-blank student name with retry on empty input.
     */
    private static String readValidName(Scanner scanner) {
        while (true) {
            System.out.print("  Enter student name (e.g., Rahul, Priya) or 'cancel': ");
            String input = scanner.nextLine().trim();

            if (isCancelInput(input)) {
                return null;
            }

            if (InputValidator.isValidName(input)) {
                return input;
            }

            System.out.println("  Error: Name cannot be empty. Please try again.");
        }
    }

    /**
     * Reads CGPA with strict validation; never crashes on bad input.
     */
    private static Double readValidCgpa(Scanner scanner) {
        while (true) {
            System.out.printf("  Enter CGPA (%.1f–%.1f, e.g., 7.8 or 9.2) or 'cancel': ",
                    InputValidator.MIN_CGPA, InputValidator.MAX_CGPA);

            String input = scanner.nextLine().trim();

            if (isCancelInput(input)) {
                return null;
            }

            try {
                double cgpa = Double.parseDouble(input);

                if (!InputValidator.isValidCgpa(cgpa)) {
                    System.out.printf("  Error: CGPA must be between %.1f and %.1f.%n",
                            InputValidator.MIN_CGPA, InputValidator.MAX_CGPA);
                    continue;
                }

                return cgpa;

            } catch (NumberFormatException ex) {
                System.out.println("  Error: Invalid number. Please enter CGPA (e.g., 7.8 or 9.25).");
            }
        }
    }

    private static boolean isCancelInput(String input) {
        return input.equalsIgnoreCase("cancel");
    }

    /**
     * Displays the current class list without exiting the application.
     */
    private static void viewCurrentClassList(List<Student> students) {
        System.out.println();

        if (students.isEmpty()) {
            System.out.println("  No students recorded yet.\n");
            return;
        }

        System.out.println("  Current Class List:");
        System.out.println("  " + "-".repeat(46));
        System.out.printf("  %-4s %-18s %8s %-16s %8s%n",
                "#", "Name", "CGPA", "Grade", "Status");
        System.out.println("  " + "-".repeat(46));

        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            String status = InputValidator.hasPassed(student.getCgpa()) ? "Pass" : "Fail";
            System.out.printf("  %-4d %-18s %8.2f %-16s %8s%n",
                    i + 1,
                    student.getName(),
                    student.getCgpa(),
                    InputValidator.getLetterGrade(student.getCgpa()),
                    status);
        }

        System.out.println("  " + "-".repeat(46));
        System.out.println();
    }
}
