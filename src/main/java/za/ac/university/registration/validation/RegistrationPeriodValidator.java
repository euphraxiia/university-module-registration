package za.ac.university.registration.validation;

import org.springframework.stereotype.Component;
import za.ac.university.registration.model.enums.RegistrationPeriod;

import java.time.LocalDate;

/**
 * Validator for registration period checking
 * Determines whether registration is currently open based on semester start dates
 */
@Component
public class RegistrationPeriodValidator {

    // Semester start dates (these would normally come from a configuration or database)
    private static final LocalDate SEMESTER_1_START = LocalDate.of(2026, 2, 16);
    private static final LocalDate SEMESTER_2_START = LocalDate.of(2026, 7, 20);

    /**
     * Check if registration is currently open for the given semester and year
     *
     * @param semester the semester number (1 or 2)
     * @param year     the academic year
     * @return true if registration is currently open
     */
    public boolean isRegistrationOpen(Integer semester, Integer year) {
        RegistrationPeriod currentPeriod = getCurrentPeriod(semester, year);
        return currentPeriod.isOpen();
    }

    /**
     * Get the current registration period for a given semester and year
     */
    public RegistrationPeriod getCurrentPeriod(Integer semester, Integer year) {
        LocalDate semesterStart = getSemesterStartDate(semester, year);
        return RegistrationPeriod.getCurrentPeriod(semesterStart);
    }

    /**
     * Check if late registration fees apply
     */
    public boolean hasLateFee(Integer semester, Integer year) {
        return getCurrentPeriod(semester, year).hasLateFee();
    }

    /**
     * Work out the semester start date
     */
    private LocalDate getSemesterStartDate(Integer semester, Integer year) {
        if (semester == 1) {
            return SEMESTER_1_START.withYear(year);
        } else {
            return SEMESTER_2_START.withYear(year);
        }
    }
}
