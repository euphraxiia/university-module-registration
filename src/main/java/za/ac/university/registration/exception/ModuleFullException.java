package za.ac.university.registration.exception;

/**
 * Thrown when a module has reached its maximum capacity
 */
public class ModuleFullException extends RegistrationException {

    private final String moduleCode;
    private final int capacity;

    public ModuleFullException(String moduleCode, int capacity) {
        super("Module " + moduleCode + " is full (capacity: " + capacity + ")",
                "MODULE_FULL");
        this.moduleCode = moduleCode;
        this.capacity = capacity;
    }

    public String getModuleCode() {
        return moduleCode;
    }

    public int getCapacity() {
        return capacity;
    }
}
