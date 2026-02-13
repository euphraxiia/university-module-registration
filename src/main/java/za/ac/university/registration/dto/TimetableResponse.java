package za.ac.university.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import za.ac.university.registration.model.TimeSlot;
import za.ac.university.registration.model.enums.DayOfWeek;

import java.util.List;
import java.util.Map;

/**
 * Response DTO for timetable information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimetableResponse {

    private Long studentId;
    private String studentName;
    private Integer semester;
    private Integer year;
    private Map<DayOfWeek, List<TimeSlot>> timetable;
    private int totalCredits;
}
