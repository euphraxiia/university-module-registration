package za.ac.university.registration.service;

import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Prerequisite;
import za.ac.university.registration.model.Student;

import java.util.List;

/**
 * Service interface for prerequisite checking
 */
public interface PrerequisiteService {

    List<Prerequisite> checkPrerequisites(Student student, Module module);

    boolean hasMetAllPrerequisites(Student student, Module module);
}
