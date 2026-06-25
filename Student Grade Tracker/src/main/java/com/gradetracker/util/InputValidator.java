package com.gradetracker.util;

/**
 * Centralizes input validation for the 10-point CGPA scale.
 */
public final class InputValidator {

    /** Minimum CGPA on the 10-point scale. */
    public static final double MIN_CGPA = 0.0;

    /** Maximum CGPA on the 10-point scale. */
    public static final double MAX_CGPA = 10.0;

    /** Passing threshold: grade C (4.0) and above. */
    public static final double PASSING_CGPA = 4.0;

    private InputValidator() {
        // Utility class — prevent instantiation.
    }

    /**
     * Validates that a student name is non-null and non-blank.
     */
    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    /**
     * Validates that CGPA falls within the acceptable range [0.0, 10.0].
     */
    public static boolean isValidCgpa(double cgpa) {
        return cgpa >= MIN_CGPA && cgpa <= MAX_CGPA;
    }

    /**
     * Returns true if the student has met the passing standard (CGPA ≥ 4.0).
     */
    public static boolean hasPassed(double cgpa) {
        return cgpa >= PASSING_CGPA;
    }

    /**
     * Maps a CGPA value to the corresponding letter grade band.
     */
    public static String getLetterGrade(double cgpa) {
        if (cgpa >= 9.0) {
            return "S  (Outstanding)";
        } else if (cgpa >= 8.0) {
            return "A+ (Excellent)";
        } else if (cgpa >= 7.0) {
            return "A  (Very Good)";
        } else if (cgpa >= 6.0) {
            return "B+ (Good)";
        } else if (cgpa >= 5.0) {
            return "B  (Above Avg)";
        } else if (cgpa >= 4.0) {
            return "C  (Average)";
        } else {
            return "F  (Fail)";
        }
    }
}
