package za.ac.university.registration.service;

import za.ac.university.registration.dto.ValidationResult;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Student;

/**
 * Service interface for validation logic
 * Demonstrates separation of concerns - validation is separate from registration
 */
public interface ValidationService {

    ValidationResult validateRegistration(Student student, Module module, Integer semester, Integer year);
}
