package za.ac.university.registration.service;

import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Student;

/**
 * Service interface for waitlist operations
 */
public interface WaitlistService {

    void addToWaitlist(Student student, Module module, Integer semester, Integer year);

    void processWaitlist(Module module, Integer semester, Integer year);

    int getWaitlistPosition(Student student, Module module, Integer semester, Integer year);
}
