package za.ac.university.registration.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;
import za.ac.university.registration.dto.RegistrationRequest;
import za.ac.university.registration.model.enums.ModuleLevel;
import za.ac.university.registration.model.enums.RegistrationStatus;
import za.ac.university.registration.model.enums.SessionType;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Registration;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.model.Timetable;
import za.ac.university.registration.repository.*;

import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the full registration flow
 * Uses @SpringBootTest with H2 in-memory database
 * Tests the complete flow from HTTP request to database persistence
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Registration Integration Tests")
class RegistrationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private TimetableRepository timetableRepository;

    private Student testStudent;
    private Module module1;
    private Module module2;
    private Module clashingModule;

    @BeforeEach
    void setUp() {
        registrationRepository.deleteAll();
        timetableRepository.deleteAll();
        moduleRepository.deleteAll();
        studentRepository.deleteAll();

        // Create test student
        testStudent = Student.builder()
                .studentNumber("u99999999")
                .firstName("Test")
                .lastName("Student")
                .email("test@tuks.co.za")
                .currentLevel(ModuleLevel.SECOND_YEAR)
                .maxCreditsPerSemester(72)
                .build();
        testStudent = studentRepository.save(testStudent);

        // Create modules
        module1 = Module.builder()
                .moduleCode("TST101")
                .moduleName("Test Module One")
                .credits(16)
                .level(ModuleLevel.SECOND_YEAR)
                .maxCapacity(100)
                .currentEnrolment(0)
                .semester(1)
                .year(2026)
                .build();
        module1 = moduleRepository.save(module1);

        module2 = Module.builder()
                .moduleCode("TST102")
                .moduleName("Test Module Two")
                .credits(16)
                .level(ModuleLevel.SECOND_YEAR)
                .maxCapacity(100)
                .currentEnrolment(0)
                .semester(1)
                .year(2026)
                .build();
        module2 = moduleRepository.save(module2);

        clashingModule = Module.builder()
                .moduleCode("TST103")
                .moduleName("Clashing Module")
                .credits(16)
                .level(ModuleLevel.SECOND_YEAR)
                .maxCapacity(100)
                .currentEnrolment(0)
                .semester(1)
                .year(2026)
                .build();
        clashingModule = moduleRepository.save(clashingModule);

        // Create non-clashing timetable slots
        Timetable slot1 = Timetable.builder()
                .module(module1)
                .dayOfWeek(za.ac.university.registration.model.enums.DayOfWeek.MONDAY)
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(10, 0))
                .venue("Room A")
                .sessionType(SessionType.LECTURE)
                .build();
        timetableRepository.save(slot1);

        Timetable slot2 = Timetable.builder()
                .module(module2)
                .dayOfWeek(za.ac.university.registration.model.enums.DayOfWeek.TUESDAY)
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(12, 0))
                .venue("Room B")
                .sessionType(SessionType.LECTURE)
                .build();
        timetableRepository.save(slot2);

        // Clashing slot: same day and time as module1
        Timetable clashSlot = Timetable.builder()
                .module(clashingModule)
                .dayOfWeek(za.ac.university.registration.model.enums.DayOfWeek.MONDAY)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(11, 0))
                .venue("Room C")
                .sessionType(SessionType.LECTURE)
                .build();
        timetableRepository.save(clashSlot);
    }

    @Nested
    @DisplayName("Full Registration Flow")
    @WithMockUser
    class FullRegistrationFlow {

        @Test
        @DisplayName("Should complete full registration cycle: register → verify → cancel")
        void shouldCompleteFullRegistrationCycle() throws Exception {
            // Step 1: Register for a module
            RegistrationRequest request = new RegistrationRequest();
            request.setStudentId(testStudent.getId());
            request.setModuleId(module1.getId());
            request.setSemester(1);
            request.setYear(2026);

            mockMvc.perform(post("/api/v1/registrations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.moduleCode").value("TST101"));

            // Step 2: Verify registration exists
            List<Registration> regs = registrationRepository.findByStudentIdAndSemesterAndYear(
                    testStudent.getId(), 1, 2026);
            assertThat(regs).hasSize(1);
            assertThat(regs.get(0).getStatus()).isEqualTo(RegistrationStatus.CONFIRMED);

            // Step 3: Cancel the registration
            Long regId = regs.get(0).getId();
            mockMvc.perform(delete("/api/v1/registrations/" + regId)
                            .with(csrf())
                            .param("reason", "Testing cancellation"))
                    .andExpect(status().isNoContent());

            // Step 4: Verify cancellation
            Registration cancelled = registrationRepository.findById(regId).orElseThrow();
            assertThat(cancelled.getStatus()).isEqualTo(RegistrationStatus.CANCELLED);
        }

        @Test
        @DisplayName("Should register for multiple non-clashing modules")
        void shouldRegisterForMultipleNonClashingModules() throws Exception {
            // Register for module 1
            RegistrationRequest req1 = new RegistrationRequest();
            req1.setStudentId(testStudent.getId());
            req1.setModuleId(module1.getId());
            req1.setSemester(1);
            req1.setYear(2026);

            mockMvc.perform(post("/api/v1/registrations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req1)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true));

            // Register for module 2 (no clash)
            RegistrationRequest req2 = new RegistrationRequest();
            req2.setStudentId(testStudent.getId());
            req2.setModuleId(module2.getId());
            req2.setSemester(1);
            req2.setYear(2026);

            mockMvc.perform(post("/api/v1/registrations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req2)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true));

            // Verify both registrations
            List<Registration> regs = registrationRepository.findByStudentIdAndSemesterAndYear(
                    testStudent.getId(), 1, 2026);
            assertThat(regs).hasSize(2);
        }
    }

    @Nested
    @DisplayName("Timetable Clash Detection Integration")
    @WithMockUser
    class TimetableClashIntegration {

        @Test
        @DisplayName("Should reject registration with timetable clash")
        void shouldRejectRegistrationWithTimetableClash() throws Exception {
            // First register for module1 (Mon 8-10)
            RegistrationRequest req1 = new RegistrationRequest();
            req1.setStudentId(testStudent.getId());
            req1.setModuleId(module1.getId());
            req1.setSemester(1);
            req1.setYear(2026);

            mockMvc.perform(post("/api/v1/registrations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req1)))
                    .andExpect(status().isCreated());

            // Try to register for clashing module (Mon 9-11 overlaps with Mon 8-10)
            RegistrationRequest req2 = new RegistrationRequest();
            req2.setStudentId(testStudent.getId());
            req2.setModuleId(clashingModule.getId());
            req2.setSemester(1);
            req2.setYear(2026);

            mockMvc.perform(post("/api/v1/registrations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req2)))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    @DisplayName("Student Timetable Retrieval")
    @WithMockUser
    class StudentTimetableRetrieval {

        @Test
        @DisplayName("Should retrieve student timetable after registration")
        void shouldRetrieveStudentTimetable() throws Exception {
            // Register for a module first
            RegistrationRequest request = new RegistrationRequest();
            request.setStudentId(testStudent.getId());
            request.setModuleId(module1.getId());
            request.setSemester(1);
            request.setYear(2026);

            mockMvc.perform(post("/api/v1/registrations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());

            // Get timetable
            mockMvc.perform(get("/api/v1/registrations/student/" + testStudent.getId() + "/timetable")
                            .param("semester", "1")
                            .param("year", "2026"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.studentName").exists())
                    .andExpect(jsonPath("$.totalCredits").value(16));
        }
    }

    @Nested
    @DisplayName("Validation Endpoint")
    @WithMockUser
    class ValidationEndpoint {

        @Test
        @DisplayName("Should validate registration before committing")
        void shouldValidateBeforeCommitting() throws Exception {
            mockMvc.perform(get("/api/v1/registrations/validate")
                            .param("studentId", String.valueOf(testStudent.getId()))
                            .param("moduleId", String.valueOf(module1.getId()))
                            .param("semester", "1")
                            .param("year", "2026"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.valid").exists());
        }
    }
}
