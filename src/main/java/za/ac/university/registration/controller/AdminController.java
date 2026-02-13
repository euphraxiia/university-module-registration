package za.ac.university.registration.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.model.Timetable;
import za.ac.university.registration.model.enums.ModuleLevel;
import za.ac.university.registration.repository.ModuleRepository;
import za.ac.university.registration.repository.StudentRepository;
import za.ac.university.registration.repository.TimetableRepository;

/**
 * Admin controller for managing modules, students, and timetable entries
 */
@RestController
@RequestMapping("/api/v1/admin")
@CrossOrigin(origins = "*")
@Tag(name = "Admin", description = "Administration operations for modules and students")
public class AdminController {

    private final ModuleRepository moduleRepository;
    private final StudentRepository studentRepository;
    private final TimetableRepository timetableRepository;

    @Autowired
    public AdminController(ModuleRepository moduleRepository,
                            StudentRepository studentRepository,
                            TimetableRepository timetableRepository) {
        this.moduleRepository = moduleRepository;
        this.studentRepository = studentRepository;
        this.timetableRepository = timetableRepository;
    }

    // ========== Module Management ==========

    @PostMapping("/modules")
    @Operation(summary = "Create a new module")
    public ResponseEntity<Module> createModule(@Valid @RequestBody Module module) {
        Module saved = moduleRepository.save(module);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/modules/{id}")
    @Operation(summary = "Update an existing module")
    public ResponseEntity<Module> updateModule(@PathVariable Long id, @Valid @RequestBody Module module) {
        return moduleRepository.findById(id)
                .map(existing -> {
                    existing.setModuleName(module.getModuleName());
                    existing.setCredits(module.getCredits());
                    existing.setLevel(module.getLevel());
                    existing.setMaxCapacity(module.getMaxCapacity());
                    existing.setDescription(module.getDescription());
                    existing.setMinimumGradeRequirement(module.getMinimumGradeRequirement());
                    return ResponseEntity.ok(moduleRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/modules/{id}")
    @Operation(summary = "Delete a module")
    public ResponseEntity<Void> deleteModule(@PathVariable Long id) {
        if (moduleRepository.existsById(id)) {
            moduleRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // ========== Student Management ==========

    @PostMapping("/students")
    @Operation(summary = "Create a new student")
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        Student saved = studentRepository.save(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/students/{id}")
    @Operation(summary = "Update student details")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @Valid @RequestBody Student student) {
        return studentRepository.findById(id)
                .map(existing -> {
                    existing.setFirstName(student.getFirstName());
                    existing.setLastName(student.getLastName());
                    existing.setEmail(student.getEmail());
                    existing.setCurrentLevel(student.getCurrentLevel());
                    existing.setMaxCreditsPerSemester(student.getMaxCreditsPerSemester());
                    return ResponseEntity.ok(studentRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ========== Timetable Management ==========

    @PostMapping("/timetable")
    @Operation(summary = "Add a timetable slot for a module")
    public ResponseEntity<Timetable> addTimetableSlot(@Valid @RequestBody Timetable timetable) {
        Timetable saved = timetableRepository.save(timetable);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @DeleteMapping("/timetable/{id}")
    @Operation(summary = "Remove a timetable slot")
    public ResponseEntity<Void> removeTimetableSlot(@PathVariable Long id) {
        if (timetableRepository.existsById(id)) {
            timetableRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
