package za.ac.university.registration.exception;

/**
 * Thrown when a student tries to register for too many credits in a semester
 */
public class CreditLimitExceededException extends RegistrationException {

    private final int currentCredits;
    private final int attemptedCredits;
    private final int maxAllowed;

    public CreditLimitExceededException(int current, int attempted, int max) {
        super(String.format("Credit limit exceeded: Current %d + Attempted %d > Maximum %d",
                current, attempted, max), "CREDIT_LIMIT_EXCEEDED");
        this.currentCredits = current;
        this.attemptedCredits = attempted;
        this.maxAllowed = max;
    }

    public int getCurrentCredits() {
        return currentCredits;
    }

    public int getAttemptedCredits() {
        return attemptedCredits;
    }

    public int getMaxAllowed() {
        return maxAllowed;
    }
}
