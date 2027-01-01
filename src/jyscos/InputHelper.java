package jyscos;

import java.util.Scanner;

/**
 * This class has reusable methods for reading and checking input from the console.
 * Every read method keeps asking until the user gives a valid answer,
 * so bad input can never crash the program.
 *
 * Student number: 21327332
 */
public class InputHelper {

    /** This is a utility class, so it is not meant to be made into an object. */
    private InputHelper() {
    }

    // ---------- Reading input ----------

    /**
     * This reads a whole number.
     *
     * @param scanner the scanner used to read what the user types
     * @param prompt  the text shown to the user
     * @return the number entered
     */
    public static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    /**
     * This reads a whole number that is zero or more.
     *
     * @param scanner the scanner used to read what the user types
     * @param prompt  the text shown to the user
     * @return the number entered
     */
    public static int readNonNegativeInt(Scanner scanner, String prompt) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("The value cannot be negative.");
        }
    }

    /**
     * This reads a whole number that is more than zero.
     *
     * @param scanner the scanner used to read what the user types
     * @param prompt  the text shown to the user
     * @return the number entered
     */
    public static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("The value must be greater than zero.");
        }
    }

    /**
     * This reads a decimal number (it can be negative, e.g. a temperature).
     *
     * @param scanner the scanner used to read what the user types
     * @param prompt  the text shown to the user
     * @return the number entered
     */
    public static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number, e.g. -18 or 1.99");
            }
        }
    }

    /**
     * This reads a decimal number that is zero or more.
     *
     * @param scanner the scanner used to read what the user types
     * @param prompt  the text shown to the user
     * @return the number entered
     */
    public static double readNonNegativeDouble(Scanner scanner, String prompt) {
        while (true) {
            double value = readDouble(scanner, prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("The value cannot be negative.");
        }
    }

    /**
     * This reads text that is not empty.
     *
     * @param scanner the scanner used to read what the user types
     * @param prompt  the text shown to the user
     * @return the text entered, trimmed
     */
    public static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This cannot be empty.");
        }
    }

    /**
     * This reads a date in the format dd/mm/yyyy.
     *
     * @param scanner the scanner used to read what the user types
     * @param prompt  the text shown to the user
     * @return the date entered, as text
     */
    public static String readDate(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (isValidDate(input)) {
                return input;
            }
            System.out.println("Please enter a valid date as dd/mm/yyyy, e.g. 25/12/2026");
        }
    }

    /**
     * This reads an email address.
     *
     * @param scanner the scanner used to read what the user types
     * @param prompt  the text shown to the user
     * @return the email entered
     */
    public static String readEmail(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (isValidEmail(input)) {
                return input;
            }
            System.out.println("Please enter a valid email, e.g. sam@example.com");
        }
    }

    /**
     * This reads a phone number.
     *
     * @param scanner the scanner used to read what the user types
     * @param prompt  the text shown to the user
     * @return the phone number entered
     */
    public static String readPhone(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (isValidPhone(input)) {
                return input;
            }
            System.out.println("Please enter 7 to 15 digits (a leading + is allowed).");
        }
    }

    /**
     * This asks a yes/no question.
     *
     * @param scanner the scanner used to read what the user types
     * @param prompt  the question shown to the user
     * @return true for yes, false for no
     */
    public static boolean readYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            }
            if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println("Please enter y or n.");
        }
    }

    // ---------- Checking values (also used by the classes and by unit tests) ----------

    /**
     * This checks a date is written as dd/mm/yyyy with sensible values.
     *
     * @param text the text to check
     * @return true if it is a valid date
     */
    public static boolean isValidDate(String text) {
        if (text == null) {
            return false;
        }
        String[] parts = text.split("/", -1);
        if (parts.length != 3) {
            return false;
        }
        try {
            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int year = Integer.parseInt(parts[2]);
            if (parts[0].length() != 2 || parts[1].length() != 2 || parts[2].length() != 4) {
                return false;
            }
            if (year < 2000 || year > 2100 || month < 1 || month > 12 || day < 1) {
                return false;
            }
            int[] daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
            int maxDay = daysInMonth[month - 1];
            boolean leapYear = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
            if (month == 2 && leapYear) {
                maxDay = 29;
            }
            return day <= maxDay;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * This checks an email looks sensible: no spaces, one @, and a dot after the @.
     *
     * @param text the text to check
     * @return true if it looks like an email address
     */
    public static boolean isValidEmail(String text) {
        if (text == null || text.contains(" ")) {
            return false;
        }
        int at = text.indexOf("@");
        if (at < 1 || at != text.lastIndexOf("@")) {
            return false;
        }
        int dot = text.lastIndexOf(".");
        return dot > at + 1 && dot < text.length() - 1;
    }

    /**
     * This checks a phone number has 7 to 15 digits, with an optional + at the start.
     * Spaces are ignored.
     *
     * @param text the text to check
     * @return true if it looks like a phone number
     */
    public static boolean isValidPhone(String text) {
        if (text == null) {
            return false;
        }
        String cleaned = text.replace(" ", "");
        if (cleaned.startsWith("+")) {
            cleaned = cleaned.substring(1);
        }
        if (cleaned.length() < 7 || cleaned.length() > 15) {
            return false;
        }
        for (int i = 0; i < cleaned.length(); i++) {
            if (!Character.isDigit(cleaned.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
