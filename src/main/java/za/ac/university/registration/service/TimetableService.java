package za.ac.university.registration.service;

import za.ac.university.registration.dto.TimetableResponse;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.model.TimeSlot;
import za.ac.university.registration.model.Timetable;
import za.ac.university.registration.model.enums.DayOfWeek;

import java.util.List;
import java.util.Map;

/**
 * Service interface for timetable operations
 */
public interface TimetableService {

    List<Timetable> findClashes(Student student, Module newModule);

    Map<DayOfWeek, List<TimeSlot>> generateTimetable(Student student);

    TimetableResponse getStudentTimetable(Long studentId, Integer semester, Integer year);
}
