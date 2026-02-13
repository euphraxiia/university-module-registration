package za.ac.university.registration.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Utility class for generating student numbers
 * Demonstrates thread-safe counter using AtomicLong
 */
public final class StudentNumberGenerator {

    private static final String PREFIX = "u";
    private static final AtomicLong counter = new AtomicLong(20000000L);

    // Private constructor to prevent instantiation
    private StudentNumberGenerator() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Generate a unique student number in the format u12345678
     * Thread-safe due to the use of AtomicLong
     *
     * @return a new student number
     */
    public static String generate() {
        return PREFIX + counter.incrementAndGet();
    }

    /**
     * Validate that a string is in the correct student number format
     *
     * @param studentNumber the student number to validate
     * @return true if the format is valid (u followed by 8 digits)
     */
    public static boolean isValidFormat(String studentNumber) {
        return studentNumber != null && studentNumber.matches("^u\\d{8}$");
    }
}
