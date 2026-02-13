package za.ac.university.registration.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Registration;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.model.Waitlist;
import za.ac.university.registration.repository.ModuleRepository;
import za.ac.university.registration.repository.RegistrationRepository;
import za.ac.university.registration.repository.WaitlistRepository;
import za.ac.university.registration.service.WaitlistService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementation of the waitlist service
 * Demonstrates queue-like data structure management
 */
@Service
@Transactional
public class WaitlistServiceImpl implements WaitlistService {

    private static final Logger logger = LoggerFactory.getLogger(WaitlistServiceImpl.class);

    private final WaitlistRepository waitlistRepository;
    private final RegistrationRepository registrationRepository;
    private final ModuleRepository moduleRepository;

    @Autowired
    public WaitlistServiceImpl(WaitlistRepository waitlistRepository,
                                RegistrationRepository registrationRepository,
                                ModuleRepository moduleRepository) {
        this.waitlistRepository = waitlistRepository;
        this.registrationRepository = registrationRepository;
        this.moduleRepository = moduleRepository;
    }

    /**
     * Add a student to the waitlist for a module
     */
    @Override
    public void addToWaitlist(Student student, Module module, Integer semester, Integer year) {
        // Check if already on waitlist
        if (waitlistRepository.existsByStudentAndModuleAndSemesterAndYearAndIsActiveTrue(
                student, module, semester, year)) {
            logger.info("Student {} is already on the waitlist for {}",
                    student.getStudentNumber(), module.getModuleCode());
            return;
        }

        // Work out the next position in the queue
        int currentCount = waitlistRepository.countByModuleAndSemesterAndYearAndIsActiveTrue(
                module, semester, year);

        Waitlist entry = Waitlist.builder()
                .student(student)
                .module(module)
                .semester(semester)
                .year(year)
                .position(currentCount + 1)
                .addedDate(LocalDateTime.now())
                .isActive(true)
                .build();

        waitlistRepository.save(entry);
        logger.info("Student {} added to waitlist for {} at position {}",
                student.getStudentNumber(), module.getModuleCode(), entry.getPosition());
    }

    /**
     * Process the waitlist when a spot opens up in a module
     * Offers the spot to the student at the front of the queue
     */
    @Override
    public void processWaitlist(Module module, Integer semester, Integer year) {
        List<Waitlist> waitlist = waitlistRepository
                .findByModuleAndSemesterAndYearAndIsActiveTrueOrderByPositionAsc(
                        module, semester, year);

        if (waitlist.isEmpty()) {
            logger.info("No students on waitlist for {}", module.getModuleCode());
            return;
        }

        if (!module.hasAvailableSpace()) {
            logger.info("Module {} still has no space available", module.getModuleCode());
            return;
        }

        // Offer spot to the first person on the waitlist
        Waitlist firstInLine = waitlist.get(0);
        Student student = firstInLine.getStudent();

        // Create and confirm registration
        Registration registration = new Registration(student, module, semester, year);
        registration.confirm();
        module.incrementEnrolment();

        registrationRepository.save(registration);
        moduleRepository.save(module);

        // Remove from waitlist
        firstInLine.deactivate();
        waitlistRepository.save(firstInLine);

        logger.info("Offered spot in {} to student {} from waitlist position {}",
                module.getModuleCode(), student.getStudentNumber(), firstInLine.getPosition());
    }

    /**
     * Get a student's position on the waitlist for a module
     *
     * @return the position (1-based), or -1 if not on the waitlist
     */
    @Override
    @Transactional(readOnly = true)
    public int getWaitlistPosition(Student student, Module module, Integer semester, Integer year) {
        return waitlistRepository
                .findByStudentAndModuleAndSemesterAndYearAndIsActiveTrue(
                        student, module, semester, year)
                .map(Waitlist::getPosition)
                .orElse(-1);
    }
}
