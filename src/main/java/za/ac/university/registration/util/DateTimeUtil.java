package za.ac.university.registration.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for date and time operations
 * Demonstrates the use of static methods and Java 8+ date/time API
 */
public final class DateTimeUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Private constructor to prevent instantiation (utility class pattern)
    private DateTimeUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Format a LocalDate to a South African date string (dd/MM/yyyy)
     */
    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : "";
    }

    /**
     * Format a LocalDateTime to a South African datetime string (dd/MM/yyyy HH:mm)
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATETIME_FORMATTER) : "";
    }

    /**
     * Get the current academic year
     */
    public static int getCurrentAcademicYear() {
        return LocalDate.now().getYear();
    }

    /**
     * Get the current semester based on the current month
     * Semester 1: February to June
     * Semester 2: July to November
     */
    public static int getCurrentSemester() {
        int month = LocalDate.now().getMonthValue();
        return (month >= 2 && month <= 6) ? 1 : 2;
    }
}
