package za.ac.university.registration.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.university.registration.dto.TimetableResponse;
import za.ac.university.registration.exception.StudentNotFoundException;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Registration;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.model.TimeSlot;
import za.ac.university.registration.model.Timetable;
import za.ac.university.registration.model.enums.DayOfWeek;
import za.ac.university.registration.model.enums.RegistrationStatus;
import za.ac.university.registration.repository.RegistrationRepository;
import za.ac.university.registration.repository.StudentRepository;
import za.ac.university.registration.repository.TimetableRepository;
import za.ac.university.registration.service.TimetableService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of the timetable service
 * Demonstrates data structure manipulation and algorithm implementation
 */
@Service
@Transactional(readOnly = true)
public class TimetableServiceImpl implements TimetableService {

    private static final Logger logger = LoggerFactory.getLogger(TimetableServiceImpl.class);

    private final RegistrationRepository registrationRepository;
    private final StudentRepository studentRepository;
    private final TimetableRepository timetableRepository;

    @Autowired
    public TimetableServiceImpl(RegistrationRepository registrationRepository,
                                 StudentRepository studentRepository,
                                 TimetableRepository timetableRepository) {
        this.registrationRepository = registrationRepository;
        this.studentRepository = studentRepository;
        this.timetableRepository = timetableRepository;
    }

    @Override
    public List<Timetable> findClashes(Student student, Module newModule) {
        List<Registration> currentRegistrations = registrationRepository
                .findByStudentAndStatus(student, RegistrationStatus.CONFIRMED);

        List<Timetable> newModuleSlots = timetableRepository.findByModule(newModule);
        List<Timetable> clashes = new ArrayList<>();

        for (Registration reg : currentRegistrations) {
            List<Timetable> existingSlots = timetableRepository.findByModule(reg.getModule());
            for (Timetable newSlot : newModuleSlots) {
                for (Timetable existingSlot : existingSlots) {
                    if (newSlot.clashesWith(existingSlot)) {
                        clashes.add(existingSlot);
                    }
                }
            }
        }

        return clashes;
    }

    /**
     * Generate a visual timetable for a student
     * Demonstrates data structure manipulation and sorting
     */
    @Override
    public Map<DayOfWeek, List<TimeSlot>> generateTimetable(Student student) {
        List<Registration> registrations = registrationRepository
                .findByStudentAndStatus(student, RegistrationStatus.CONFIRMED);

        Map<DayOfWeek, List<TimeSlot>> timetable = new LinkedHashMap<>();

        // Initialise empty lists for each day
        for (DayOfWeek day : DayOfWeek.values()) {
            timetable.put(day, new ArrayList<>());
        }

        // Populate timetable with slots
        for (Registration reg : registrations) {
            List<Timetable> slots = timetableRepository.findByModule(reg.getModule());
            for (Timetable slot : slots) {
                TimeSlot slotInfo = TimeSlot.builder()
                        .moduleCode(slot.getModule().getModuleCode())
                        .moduleName(slot.getModule().getModuleName())
                        .startTime(slot.getStartTime())
                        .endTime(slot.getEndTime())
                        .venue(slot.getVenue())
                        .sessionType(slot.getSessionType())
                        .build();
                timetable.get(slot.getDayOfWeek()).add(slotInfo);
            }
        }

        // Sort slots by start time for each day
        for (List<TimeSlot> daySlots : timetable.values()) {
            daySlots.sort(Comparator.comparing(TimeSlot::getStartTime));
        }

        return timetable;
    }

    @Override
    public TimetableResponse getStudentTimetable(Long studentId, Integer semester, Integer year) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));

        Map<DayOfWeek, List<TimeSlot>> timetable = generateTimetable(student);

        // Calculate total credits from confirmed registrations via repository query
        // rather than relying on lazy-loaded entity collection
        List<Registration> confirmedRegistrations = registrationRepository
                .findByStudentAndStatus(student, RegistrationStatus.CONFIRMED);
        int totalCredits = confirmedRegistrations.stream()
                .mapToInt(r -> r.getModule().getCredits())
                .sum();

        return TimetableResponse.builder()
                .studentId(studentId)
                .studentName(student.getFullName())
                .semester(semester)
                .year(year)
                .timetable(timetable)
                .totalCredits(totalCredits)
                .build();
    }
}
