package za.ac.university.registration.exception;

/**
 * Thrown when a module cannot be found in the system
 */
public class ModuleNotFoundException extends RegistrationException {

    public ModuleNotFoundException(String message) {
        super(message, "MODULE_NOT_FOUND");
    }

    public ModuleNotFoundException(Long moduleId) {
        super("Module not found with ID: " + moduleId, "MODULE_NOT_FOUND");
    }
}
