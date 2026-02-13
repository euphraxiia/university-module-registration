package za.ac.university.registration.exception;

/**
 * Thrown when a student cannot be found in the system
 */
public class StudentNotFoundException extends RegistrationException {

    public StudentNotFoundException(String message) {
        super(message, "STUDENT_NOT_FOUND");
    }

    public StudentNotFoundException(Long studentId) {
        super("Student not found with ID: " + studentId, "STUDENT_NOT_FOUND");
    }
}
