package za.ac.university.registration.validation;

import org.springframework.stereotype.Component;
import za.ac.university.registration.model.Student;

/**
 * Validator for credit limit enforcement
 * Ensures students do not exceed their maximum allowed credits per semester
 */
@Component
public class CreditLimitValidator {

    /**
     * Check if the student can register for additional credits without exceeding the limit
     *
     * @param student           the student to check
     * @param additionalCredits the number of credits for the new module
     * @return true if the student has room for the additional credits
     */
    public boolean canRegisterForCredits(Student student, int additionalCredits) {
        return student.canRegisterForCredits(additionalCredits);
    }

    /**
     * Work out how many credits the student still has available
     *
     * @param student the student to check
     * @return the number of remaining credits available
     */
    public int getRemainingCredits(Student student) {
        return student.getMaxCreditsPerSemester() - student.calculateCurrentCredits();
    }
}
