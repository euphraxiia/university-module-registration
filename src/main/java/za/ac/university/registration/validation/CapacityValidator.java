package za.ac.university.registration.validation;

import org.springframework.stereotype.Component;
import za.ac.university.registration.model.Module;

/**
 * Validator for module capacity checking
 */
@Component
public class CapacityValidator {

    /**
     * Check if the module still has available capacity
     *
     * @param module the module to check
     * @return true if there is space available
     */
    public boolean hasCapacity(Module module) {
        return module.hasAvailableSpace();
    }

    /**
     * Get the number of available spots
     */
    public int getAvailableSpots(Module module) {
        return module.getAvailableSpots();
    }
}
