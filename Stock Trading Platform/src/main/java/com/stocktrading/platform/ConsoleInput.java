package com.stocktrading.platform;

import java.math.BigDecimal;
import java.util.Scanner;

/**
 * Centralizes defensive console input parsing so the UI layer never crashes on bad input.
 */
public final class ConsoleInput {

    private ConsoleInput() {
    }

    public static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String raw = scanner.nextLine().trim();
                int value = Integer.parseInt(raw);
                if (value <= 0) {
                    System.out.println("Please enter a positive whole number.");
                    continue;
                }
                return value;
            } catch (NumberFormatException ex) {
                System.out.println("Invalid input. Please enter a valid whole number.");
            }
        }
    }

    public static int readMenuChoice(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                String raw = scanner.nextLine().trim();
                int value = Integer.parseInt(raw);
                if (value < min || value > max) {
                    System.out.printf("Please enter a number between %d and %d.%n", min, max);
                    continue;
                }
                return value;
            } catch (NumberFormatException ex) {
                System.out.println("Invalid input. Please enter a valid menu number.");
            }
        }
    }

    public static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                System.out.println("Input cannot be empty. Please try again.");
                continue;
            }
            return value;
        }
    }

    public static BigDecimal readPositiveMoney(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String raw = scanner.nextLine().trim();
                BigDecimal value = new BigDecimal(raw);
                if (value.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Amount must be greater than zero.");
                    continue;
                }
                return value.setScale(2, java.math.RoundingMode.HALF_UP);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid amount. Please enter a valid decimal number.");
            }
        }
    }

    public static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
