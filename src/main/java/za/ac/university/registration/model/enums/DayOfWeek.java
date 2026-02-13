package za.ac.university.registration.model.enums;

/**
 * Represents the days of the week for timetable scheduling
 * Uses a custom enum rather than java.time.DayOfWeek for additional behaviour
 */
public enum DayOfWeek {

    MONDAY("Mon", 1),
    TUESDAY("Tue", 2),
    WEDNESDAY("Wed", 3),
    THURSDAY("Thu", 4),
    FRIDAY("Fri", 5),
    SATURDAY("Sat", 6);

    private final String shortName;
    private final int dayNumber;

    DayOfWeek(String shortName, int dayNumber) {
        this.shortName = shortName;
        this.dayNumber = dayNumber;
    }

    public String getShortName() {
        return shortName;
    }

    public int getDayNumber() {
        return dayNumber;
    }

    /**
     * Check if this is a weekday (Monday to Friday)
     */
    public boolean isWeekday() {
        return this != SATURDAY;
    }
}
