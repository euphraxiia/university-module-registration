package za.ac.university.registration.validation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Registration;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.model.Timetable;
import za.ac.university.registration.model.enums.RegistrationStatus;
import za.ac.university.registration.repository.RegistrationRepository;
import za.ac.university.registration.repository.TimetableRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Validator for timetable clash detection
 * Demonstrates algorithm implementation for detecting time overlaps
 */
@Component
public class TimetableValidator {

    private final RegistrationRepository registrationRepository;
    private final TimetableRepository timetableRepository;

    @Autowired
    public TimetableValidator(RegistrationRepository registrationRepository,
                              TimetableRepository timetableRepository) {
        this.registrationRepository = registrationRepository;
        this.timetableRepository = timetableRepository;
    }

    /**
     * Find any timetable clashes between the new module and the student's existing modules
     * Demonstrates collection operations and algorithmic thinking
     *
     * Uses repository queries to fetch timetable slots rather than navigating lazy-loaded
     * entity relationships, ensuring reliable operation regardless of persistence context state
     *
     * @param student   the student whose timetable to check
     * @param newModule the module the student wants to register for
     * @return a list of clashing timetable slots (empty if no clashes)
     */
    public List<Timetable> findClashes(Student student, Module newModule) {
        // Get all confirmed registrations for the student
        List<Registration> currentRegistrations = registrationRepository
                .findByStudentAndStatus(student, RegistrationStatus.CONFIRMED);

        // Get timetable slots for the new module via repository query
        List<Timetable> newModuleSlots = timetableRepository.findByModule(newModule);

        List<Timetable> clashes = new ArrayList<>();

        // Check each existing module against the new module
        for (Registration reg : currentRegistrations) {
            List<Timetable> existingSlots = timetableRepository.findByModule(reg.getModule());

            // Check for clashes between all slot combinations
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
}
