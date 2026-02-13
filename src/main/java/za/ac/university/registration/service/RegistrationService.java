package za.ac.university.registration.service;

import za.ac.university.registration.dto.RegistrationResponse;
import za.ac.university.registration.dto.ValidationResult;
import za.ac.university.registration.model.Registration;

import java.util.List;

/**
 * Service interface for registration operations
 * Demonstrates interface-based design and abstraction
 */
public interface RegistrationService {

    RegistrationResponse registerForModule(Long studentId, Long moduleId, Integer semester, Integer year);

    void cancelRegistration(Long registrationId, String reason);

    List<Registration> getStudentRegistrations(Long studentId, Integer semester, Integer year);

    ValidationResult validateRegistration(Long studentId, Long moduleId);
}
