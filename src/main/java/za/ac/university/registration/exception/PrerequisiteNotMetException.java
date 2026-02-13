package za.ac.university.registration.exception;

import java.util.List;

/**
 * Thrown when prerequisite requirements are not met for a module
 */
public class PrerequisiteNotMetException extends RegistrationException {

    private final List<String> missingPrerequisites;

    public PrerequisiteNotMetException(List<String> missing) {
        super("Prerequisites not met: " + String.join(", ", missing),
                "PREREQUISITES_NOT_MET");
        this.missingPrerequisites = missing;
    }

    public List<String> getMissingPrerequisites() {
        return missingPrerequisites;
    }
}
