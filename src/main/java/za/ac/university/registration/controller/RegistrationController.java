package za.ac.university.registration.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.ac.university.registration.dto.RegistrationRequest;
import za.ac.university.registration.dto.RegistrationResponse;
import za.ac.university.registration.dto.TimetableResponse;
import za.ac.university.registration.dto.ValidationResult;
import za.ac.university.registration.model.Registration;
import za.ac.university.registration.model.enums.RegistrationStatus;
import za.ac.university.registration.service.RegistrationService;
import za.ac.university.registration.service.TimetableService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for registration operations
 * Demonstrates REST API design, HTTP status codes, and proper endpoint structure
 */
@RestController
@RequestMapping("/api/v1/registrations")
@CrossOrigin(origins = "*")
@Tag(name = "Registration", description = "Module registration operations")
public class RegistrationController {

    private final RegistrationService registrationService;
    private final TimetableService timetableService;

    @Autowired
    public RegistrationController(RegistrationService registrationService,
                                   TimetableService timetableService) {
        this.registrationService = registrationService;
        this.timetableService = timetableService;
    }

    /**
     * Register a student for a module
     * POST /api/v1/registrations
     */
    @PostMapping
    @Operation(summary = "Register for a module", description = "Register a student for a module with full validation")
    public ResponseEntity<RegistrationResponse> registerForModule(
            @Valid @RequestBody RegistrationRequest request) {

        RegistrationResponse response = registrationService.registerForModule(
                request.getStudentId(),
                request.getModuleId(),
                request.getSemester(),
                request.getYear()
        );

        HttpStatus status = response.isSuccess() ? HttpStatus.CREATED : HttpStatus.ACCEPTED;
        return ResponseEntity.status(status).body(response);
    }

    /**
     * Validate a registration before submitting
     * GET /api/v1/registrations/validate
     */
    @GetMapping("/validate")
    @Operation(summary = "Validate registration", description = "Check if a registration would be valid without actually registering")
    public ResponseEntity<ValidationResult> validateRegistration(
            @RequestParam Long studentId,
            @RequestParam Long moduleId) {

        ValidationResult result = registrationService.validateRegistration(studentId, moduleId);
        return ResponseEntity.ok(result);
    }

    /**
     * Get a student's registrations for a semester
     * GET /api/v1/registrations/student/{studentId}
     */
    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get student registrations", description = "Retrieve all registrations for a student in a given semester")
    public ResponseEntity<List<RegistrationResponse>> getStudentRegistrations(
            @PathVariable Long studentId,
            @RequestParam Integer semester,
            @RequestParam Integer year) {

        List<Registration> registrations = registrationService
                .getStudentRegistrations(studentId, semester, year);

        List<RegistrationResponse> responses = registrations.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    /**
     * Cancel a registration
     * DELETE /api/v1/registrations/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel registration", description = "Cancel an existing module registration")
    public ResponseEntity<Void> cancelRegistration(
            @PathVariable Long id,
            @RequestParam String reason) {

        registrationService.cancelRegistration(id, reason);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get a student's timetable
     * GET /api/v1/registrations/student/{studentId}/timetable
     */
    @GetMapping("/student/{studentId}/timetable")
    @Operation(summary = "Get student timetable", description = "Generate and retrieve a student's weekly timetable")
    public ResponseEntity<TimetableResponse> getStudentTimetable(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "1") Integer semester,
            @RequestParam(defaultValue = "2026") Integer year) {

        TimetableResponse timetable = timetableService.getStudentTimetable(studentId, semester, year);
        return ResponseEntity.ok(timetable);
    }

    /**
     * Helper method to convert a Registration entity to a RegistrationResponse DTO
     */
    private RegistrationResponse toResponse(Registration registration) {
        return RegistrationResponse.builder()
                .registrationId(registration.getId())
                .moduleCode(registration.getModule().getModuleCode())
                .moduleName(registration.getModule().getModuleName())
                .success(registration.getStatus() == RegistrationStatus.CONFIRMED)
                .waitlisted(false)
                .status(registration.getStatus().name())
                .build();
    }
}
