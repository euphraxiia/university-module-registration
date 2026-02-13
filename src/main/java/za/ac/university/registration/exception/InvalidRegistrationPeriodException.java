package za.ac.university.registration.exception;

/**
 * Thrown when a registration attempt is made outside the allowed registration period
 */
public class InvalidRegistrationPeriodException extends RegistrationException {

    public InvalidRegistrationPeriodException(String message) {
        super(message, "INVALID_REGISTRATION_PERIOD");
    }
}
