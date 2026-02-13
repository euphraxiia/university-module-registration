package za.ac.university.registration.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import za.ac.university.registration.model.enums.SessionType;

import java.time.LocalTime;

/**
 * Data Transfer Object representing a time slot for timetable display purposes
 * This is not a JPA entity - it is used for transferring timetable data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeSlot {

    private String moduleCode;
    private String moduleName;
    private LocalTime startTime;
    private LocalTime endTime;
    private String venue;
    private SessionType sessionType;

    /**
     * Get a formatted display string for this time slot
     */
    public String getFormattedDisplay() {
        return String.format("%s - %s (%s) at %s [%s]",
                startTime, endTime, moduleCode, venue,
                sessionType != null ? sessionType.getDisplayName() : "");
    }
}
