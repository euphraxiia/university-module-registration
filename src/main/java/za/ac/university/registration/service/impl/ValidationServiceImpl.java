package za.ac.university.registration.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.university.registration.dto.ValidationResult;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Prerequisite;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.model.Timetable;
import za.ac.university.registration.service.ValidationService;
import za.ac.university.registration.validation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the validation service
 * Demonstrates separation of concerns and single responsibility principle
 * Each validator focuses on one aspect of the registration rules
 */
@Service
public class ValidationServiceImpl implements ValidationService {

    private static final Logger logger = LoggerFactory.getLogger(ValidationServiceImpl.class);

    private final CreditLimitValidator creditLimitValidator;
    private final TimetableValidator timetableValidator;
    private final PrerequisiteValidator prerequisiteValidator;
    private final CapacityValidator capacityValidator;
    private final RegistrationPeriodValidator periodValidator;

    @Autowired
    public ValidationServiceImpl(
            CreditLimitValidator creditLimitValidator,
            TimetableValidator timetableValidator,
            PrerequisiteValidator prerequisiteValidator,
            CapacityValidator capacityValidator,
            RegistrationPeriodValidator periodValidator) {
        this.creditLimitValidator = creditLimitValidator;
        this.timetableValidator = timetableValidator;
        this.prerequisiteValidator = prerequisiteValidator;
        this.capacityValidator = capacityValidator;
        this.periodValidator = periodValidator;
    }

    /**
     * Run all validation checks for a registration attempt
     * Returns a result with all errors and warnings found
     */
    @Override
    public ValidationResult validateRegistration(Student student, Module module,
                                                 Integer semester, Integer year) {
        logger.debug("Validating registration for student {} and module {}",
                student.getStudentNumber(), module.getModuleCode());

        ValidationResult result = new ValidationResult(true, new java.util.ArrayList<>(), new java.util.ArrayList<>());

        // Check registration period
        if (!periodValidator.isRegistrationOpen(semester, year)) {
            result.addError("Registration period is not currently open for semester "
                    + semester + " " + year);
        }

        // Check credit limit
        if (!creditLimitValidator.canRegisterForCredits(student, module.getCredits())) {
            int current = student.calculateCurrentCredits();
            result.addError(String.format(
                    "Would exceed credit limit: %d current + %d attempted > %d maximum",
                    current, module.getCredits(), student.getMaxCreditsPerSemester()));
        }

        // Check for timetable clashes
        List<Timetable> clashes = timetableValidator.findClashes(student, module);
        if (!clashes.isEmpty()) {
            String clashDetails = clashes.stream()
                    .map(t -> t.getModule().getModuleCode() + " (" + t.getFormattedSlot() + ")")
                    .collect(Collectors.joining(", "));
            result.addError("Timetable clash detected with: " + clashDetails);
        }

        // Check prerequisites
        List<Prerequisite> unmetPrereqs = prerequisiteValidator.checkPrerequisites(student, module);
        if (!unmetPrereqs.isEmpty()) {
            String missing = unmetPrereqs.stream()
                    .map(p -> p.getRequiredModule().getModuleCode())
                    .collect(Collectors.joining(", "));
            result.addError("Missing prerequisites: " + missing);
        }

        // Check module level
        if (!student.getCurrentLevel().canRegisterFor(module.getLevel())) {
            result.addError("Student level " + student.getCurrentLevel().getDisplayName()
                    + " cannot register for " + module.getLevel().getDisplayName() + " modules");
        }

        // Check module capacity (this is a warning, not an error - student can join waitlist)
        if (!capacityValidator.hasCapacity(module)) {
            result.addWarning("Module is at full capacity. You will be added to the waitlist.");
        }

        // Check late registration
        if (periodValidator.hasLateFee(semester, year)) {
            result.addWarning("Late registration fee will apply.");
        }

        logger.debug("Validation result for student {} and module {}: valid={}, errors={}, warnings={}",
                student.getStudentNumber(), module.getModuleCode(),
                result.isValid(), result.getErrors().size(), result.getWarnings().size());

        return result;
    }
}
