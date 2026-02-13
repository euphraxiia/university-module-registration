package za.ac.university.registration.model.enums;

import java.time.LocalDate;

/**
 * Represents the different registration periods in the academic calendar
 * Demonstrates enum with complex behaviour and date-based logic
 */
public enum RegistrationPeriod {

    EARLY("Early Registration", -30, -14),
    NORMAL("Normal Registration", -14, 0),
    LATE("Late Registration", 0, 7),
    CLOSED("Registration Closed", 0, 0);

    private final String description;
    private final int startOffsetDays;
    private final int endOffsetDays;

    RegistrationPeriod(String description, int startOffsetDays, int endOffsetDays) {
        this.description = description;
        this.startOffsetDays = startOffsetDays;
        this.endOffsetDays = endOffsetDays;
    }

    public String getDescription() {
        return description;
    }

    public int getStartOffsetDays() {
        return startOffsetDays;
    }

    public int getEndOffsetDays() {
        return endOffsetDays;
    }

    /**
     * Determine which registration period is active based on the semester start date
     */
    public static RegistrationPeriod getCurrentPeriod(LocalDate semesterStartDate) {
        LocalDate today = LocalDate.now();
        long daysUntilStart = java.time.temporal.ChronoUnit.DAYS.between(today, semesterStartDate);

        if (daysUntilStart >= 14 && daysUntilStart <= 30) {
            return EARLY;
        } else if (daysUntilStart >= 0 && daysUntilStart < 14) {
            return NORMAL;
        } else if (daysUntilStart >= -7 && daysUntilStart < 0) {
            return LATE;
        } else {
            return CLOSED;
        }
    }

    /**
     * Check if late registration fees apply
     */
    public boolean hasLateFee() {
        return this == LATE;
    }

    /**
     * Check if registration is allowed
     */
    public boolean isOpen() {
        return this != CLOSED;
    }
}
