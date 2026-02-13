package za.ac.university.registration.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.university.registration.dto.RegistrationResponse;
import za.ac.university.registration.dto.ValidationResult;
import za.ac.university.registration.exception.ModuleNotFoundException;
import za.ac.university.registration.exception.RegistrationException;
import za.ac.university.registration.exception.StudentNotFoundException;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Registration;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.repository.ModuleRepository;
import za.ac.university.registration.repository.RegistrationRepository;
import za.ac.university.registration.repository.StudentRepository;
import za.ac.university.registration.service.RegistrationService;
import za.ac.university.registration.service.ValidationService;
import za.ac.university.registration.service.WaitlistService;

import java.util.List;

/**
 * Implementation of the registration service
 * Demonstrates dependency injection, transaction management, and business logic orchestration
 */
@Service
@Transactional
public class RegistrationServiceImpl implements RegistrationService {

    private static final Logger logger = LoggerFactory.getLogger(RegistrationServiceImpl.class);

    private final StudentRepository studentRepository;
    private final ModuleRepository moduleRepository;
    private final RegistrationRepository registrationRepository;
    private final ValidationService validationService;
    private final WaitlistService waitlistService;

    @Autowired
    public RegistrationServiceImpl(
            StudentRepository studentRepository,
            ModuleRepository moduleRepository,
            RegistrationRepository registrationRepository,
            ValidationService validationService,
            WaitlistService waitlistService) {
        this.studentRepository = studentRepository;
        this.moduleRepository = moduleRepository;
        this.registrationRepository = registrationRepository;
        this.validationService = validationService;
        this.waitlistService = waitlistService;
    }

    /**
     * Register a student for a module with all validations
     * Demonstrates transaction management and business logic orchestration
     */
    @Override
    public RegistrationResponse registerForModule(Long studentId, Long moduleId,
                                                   Integer semester, Integer year) {
        logger.info("Attempting to register student {} for module {} (semester {}, year {})",
                studentId, moduleId, semester, year);

        // Find student and module
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));

        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ModuleNotFoundException(moduleId));

        // Check if already registered
        if (registrationRepository.existsByStudentAndModuleAndSemesterAndYear(
                student, module, semester, year)) {
            throw new RegistrationException(
                    "Student is already registered for " + module.getModuleCode(),
                    "ALREADY_REGISTERED"
            );
        }

        // Run all validations
        ValidationResult validation = validationService.validateRegistration(
                student, module, semester, year);

        if (!validation.isValid()) {
            throw new RegistrationException(
                    "Registration validation failed: " + String.join("; ", validation.getErrors()),
                    "VALIDATION_FAILED"
            );
        }

        // Check if module has space
        if (!module.hasAvailableSpace()) {
            // Add to waitlist instead
            waitlistService.addToWaitlist(student, module, semester, year);
            logger.info("Module {} is full. Student {} added to waitlist.",
                    module.getModuleCode(), student.getStudentNumber());

            return RegistrationResponse.builder()
                    .message("Module is full. You have been added to the waitlist.")
                    .success(false)
                    .waitlisted(true)
                    .moduleCode(module.getModuleCode())
                    .moduleName(module.getModuleName())
                    .status("WAITLISTED")
                    .build();
        }

        // Create registration
        Registration registration = new Registration(student, module, semester, year);
        registration.confirm();

        // Update module enrolment
        module.incrementEnrolment();

        // Save everything
        Registration savedRegistration = registrationRepository.save(registration);
        moduleRepository.save(module);

        logger.info("Successfully registered student {} for module {}",
                student.getStudentNumber(), module.getModuleCode());

        return RegistrationResponse.builder()
                .registrationId(savedRegistration.getId())
                .message("Successfully registered for " + module.getModuleName())
                .success(true)
                .waitlisted(false)
                .moduleCode(module.getModuleCode())
                .moduleName(module.getModuleName())
                .status("CONFIRMED")
                .build();
    }

    /**
     * Cancel a registration and free up the spot
     * Also processes the waitlist to offer the spot to the next student
     */
    @Override
    public void cancelRegistration(Long registrationId, String reason) {
        logger.info("Cancelling registration {} with reason: {}", registrationId, reason);

        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RegistrationException(
                        "Registration not found: " + registrationId,
                        "REGISTRATION_NOT_FOUND"
                ));

        // Cancel the registration
        registration.cancel(reason);

        // Free up space in the module
        Module module = registration.getModule();
        module.decrementEnrolment();

        // Save changes
        registrationRepository.save(registration);
        moduleRepository.save(module);

        // Check waitlist and offer the spot to the next person
        waitlistService.processWaitlist(module, registration.getSemester(), registration.getYear());

        logger.info("Registration {} cancelled successfully", registrationId);
    }

    /**
     * Get all registrations for a student in a given semester and year
     */
    @Override
    @Transactional(readOnly = true)
    public List<Registration> getStudentRegistrations(Long studentId, Integer semester, Integer year) {
        return registrationRepository.findByStudentIdAndSemesterAndYear(studentId, semester, year);
    }

    /**
     * Validate a potential registration without actually registering
     */
    @Override
    @Transactional(readOnly = true)
    public ValidationResult validateRegistration(Long studentId, Long moduleId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));

        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ModuleNotFoundException(moduleId));

        return validationService.validateRegistration(student, module, 1, 2026);
    }
}
