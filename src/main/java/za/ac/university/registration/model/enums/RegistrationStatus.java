package za.ac.university.registration.model.enums;

/**
 * Represents the status of a module registration
 * Demonstrates enum types with descriptive behaviour in Java
 */
public enum RegistrationStatus {

    PENDING("Pending confirmation"),
    CONFIRMED("Registration confirmed"),
    CANCELLED("Registration cancelled"),
    DROPPED("Module dropped"),
    WAITLISTED("On waiting list");

    private final String description;

    RegistrationStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this status allows cancellation
     */
    public boolean isCancellable() {
        return this == PENDING || this == CONFIRMED;
    }

    /**
     * Check if this status counts as an active registration
     */
    public boolean isActive() {
        return this == PENDING || this == CONFIRMED;
    }
}
