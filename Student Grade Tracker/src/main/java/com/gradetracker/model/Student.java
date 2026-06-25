package com.gradetracker.model;

/**
 * Domain entity representing a student and their CGPA.
 * CGPA is recorded on the standard 10-point scale.
 */
public class Student {

    private final String name;
    private final double cgpa;

    public Student(String name, double cgpa) {
        this.name = name;
        this.cgpa = cgpa;
    }

    public String getName() {
        return name;
    }

    public double getCgpa() {
        return cgpa;
    }

    @Override
    public String toString() {
        return String.format("%-20s %5.2f / 10", name, cgpa);
    }
}
