package za.ac.university.registration.exception;

/**
 * Base exception for all registration-related errors
 * Demonstrates exception hierarchy design - all custom exceptions extend this
 */
public class RegistrationException extends RuntimeException {

    private final String errorCode;

    public RegistrationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public RegistrationException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
