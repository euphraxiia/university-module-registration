package za.ac.university.registration.service.impl;

import org.springframework.stereotype.Service;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Prerequisite;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.service.PrerequisiteService;
import za.ac.university.registration.validation.PrerequisiteValidator;

import java.util.List;

/**
 * Implementation of the prerequisite service
 * Delegates to the PrerequisiteValidator component
 */
@Service
public class PrerequisiteServiceImpl implements PrerequisiteService {

    private final PrerequisiteValidator prerequisiteValidator;

    public PrerequisiteServiceImpl(PrerequisiteValidator prerequisiteValidator) {
        this.prerequisiteValidator = prerequisiteValidator;
    }

    @Override
    public List<Prerequisite> checkPrerequisites(Student student, Module module) {
        return prerequisiteValidator.checkPrerequisites(student, module);
    }

    @Override
    public boolean hasMetAllPrerequisites(Student student, Module module) {
        return prerequisiteValidator.hasMetAllPrerequisites(student, module);
    }
}
