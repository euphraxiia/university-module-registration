package za.ac.university.registration.validation;

import org.springframework.stereotype.Component;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Prerequisite;
import za.ac.university.registration.model.Student;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Validator for prerequisite checking
 * Verifies that a student has completed (or is taking) all required prerequisite modules
 */
@Component
public class PrerequisiteValidator {

    /**
     * Check which prerequisites the student has not met for the given module
     *
     * @param student the student to check
     * @param module  the module whose prerequisites to verify
     * @return a list of unmet prerequisites (empty if all are met)
     */
    public List<Prerequisite> checkPrerequisites(Student student, Module module) {
        Set<Prerequisite> prerequisites = module.getPrerequisites();

        if (prerequisites == null || prerequisites.isEmpty()) {
            return Collections.emptyList();
        }

        return prerequisites.stream()
                .filter(prereq -> !prereq.isCorequisiteRequirement())
                .filter(prereq -> !prereq.isMetBy(student.getRegistrations()))
                .collect(Collectors.toList());
    }

    /**
     * Check if all prerequisites have been met
     */
    public boolean hasMetAllPrerequisites(Student student, Module module) {
        return checkPrerequisites(student, module).isEmpty();
    }
}
