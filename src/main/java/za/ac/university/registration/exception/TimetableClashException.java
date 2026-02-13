package za.ac.university.registration.exception;

import za.ac.university.registration.model.TimeSlot;

import java.util.List;

/**
 * Thrown when there is a timetable clash between modules
 */
public class TimetableClashException extends RegistrationException {

    private final List<TimeSlot> clashingSlots;

    public TimetableClashException(String message, List<TimeSlot> clashingSlots) {
        super(message, "TIMETABLE_CLASH");
        this.clashingSlots = clashingSlots;
    }

    public List<TimeSlot> getClashingSlots() {
        return clashingSlots;
    }
}
