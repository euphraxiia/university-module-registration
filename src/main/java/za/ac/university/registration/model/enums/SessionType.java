package za.ac.university.registration.model.enums;

/**
 * Represents the type of academic session in a timetable slot
 */
public enum SessionType {

    LECTURE("Lecture"),
    TUTORIAL("Tutorial"),
    PRACTICAL("Practical"),
    SEMINAR("Seminar");

    private final String displayName;

    SessionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
