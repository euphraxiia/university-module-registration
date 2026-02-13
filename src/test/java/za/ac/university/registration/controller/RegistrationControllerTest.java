package za.ac.university.registration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import za.ac.university.registration.dto.RegistrationRequest;
import za.ac.university.registration.dto.RegistrationResponse;
import za.ac.university.registration.dto.TimetableResponse;
import za.ac.university.registration.dto.ValidationResult;
import za.ac.university.registration.model.enums.RegistrationStatus;
import za.ac.university.registration.exception.StudentNotFoundException;
import za.ac.university.registration.exception.ModuleNotFoundException;
import za.ac.university.registration.exception.RegistrationException;
import za.ac.university.registration.model.Registration;
import za.ac.university.registration.service.RegistrationService;
import za.ac.university.registration.service.TimetableService;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests for RegistrationController using MockMvc
 * Tests HTTP request handling, response codes, and JSON serialization
 */
@WebMvcTest(RegistrationController.class)
@DisplayName("Registration Controller Tests")
class RegistrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RegistrationService registrationService;

    @MockBean
    private TimetableService timetableService;

    private RegistrationRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new RegistrationRequest();
        validRequest.setStudentId(1L);
        validRequest.setModuleId(1L);
        validRequest.setSemester(1);
        validRequest.setYear(2026);
    }

    @Nested
    @DisplayName("POST /api/v1/registrations")
    @WithMockUser
    class RegisterModule {

        @Test
        @DisplayName("Should return 200 OK for successful registration")
        void shouldReturnOkForSuccessfulRegistration() throws Exception {
            // Given
            RegistrationResponse response = RegistrationResponse.builder()
                    .registrationId(1L)
                    .message("Successfully registered for COS212")
                    .success(true)
                    .waitlisted(false)
                    .moduleCode("COS212")
                    .moduleName("Data Structures and Algorithms")
                    .status("CONFIRMED")
                    .build();

            when(registrationService.registerForModule(anyLong(), anyLong(), anyInt(), anyInt()))
                    .thenReturn(response);

            // When/Then
            mockMvc.perform(post("/api/v1/registrations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.moduleCode").value("COS212"));
        }

        @Test
        @DisplayName("Should return 404 when student not found")
        void shouldReturn404WhenStudentNotFound() throws Exception {
            // Given
            when(registrationService.registerForModule(anyLong(), anyLong(), anyInt(), anyInt()))
                    .thenThrow(new StudentNotFoundException(1L));

            // When/Then
            mockMvc.perform(post("/api/v1/registrations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should return 404 when module not found")
        void shouldReturn404WhenModuleNotFound() throws Exception {
            // Given
            when(registrationService.registerForModule(anyLong(), anyLong(), anyInt(), anyInt()))
                    .thenThrow(new ModuleNotFoundException(1L));

            // When/Then
            mockMvc.perform(post("/api/v1/registrations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should return 400 for invalid request body")
        void shouldReturn400ForInvalidRequest() throws Exception {
            // Given - missing required fields
            RegistrationRequest invalidRequest = new RegistrationRequest();

            // When/Then
            mockMvc.perform(post("/api/v1/registrations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 409 CONFLICT when registration fails validation")
        void shouldReturn409WhenRegistrationConflict() throws Exception {
            // Given
            when(registrationService.registerForModule(anyLong(), anyLong(), anyInt(), anyInt()))
                    .thenThrow(new RegistrationException("Timetable clash detected", "TIMETABLE_CLASH"));

            // When/Then
            mockMvc.perform(post("/api/v1/registrations")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/registrations/student/{studentId}")
    @WithMockUser
    class GetStudentRegistrations {

        @Test
        @DisplayName("Should return student registrations")
        void shouldReturnStudentRegistrations() throws Exception {
            // Given
            when(registrationService.getStudentRegistrations(1L, 1, 2026))
                    .thenReturn(Collections.emptyList());

            // When/Then
            mockMvc.perform(get("/api/v1/registrations/student/1")
                            .param("semester", "1")
                            .param("year", "2026"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }
    }

    @Nested
    @DisplayName("DELETE /api/v1/registrations/{id}")
    @WithMockUser
    class CancelRegistration {

        @Test
        @DisplayName("Should cancel registration successfully")
        void shouldCancelRegistrationSuccessfully() throws Exception {
            // Given
            doNothing().when(registrationService).cancelRegistration(eq(1L), anyString());

            // When/Then
            mockMvc.perform(delete("/api/v1/registrations/1")
                            .with(csrf())
                            .param("reason", "No longer needed"))
                    .andExpect(status().isNoContent());

            verify(registrationService, times(1)).cancelRegistration(eq(1L), anyString());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/registrations/student/{studentId}/timetable")
    @WithMockUser
    class GetStudentTimetable {

        @Test
        @DisplayName("Should return student timetable")
        void shouldReturnStudentTimetable() throws Exception {
            // Given
            TimetableResponse timetableResponse = TimetableResponse.builder()
                    .studentId(1L)
                    .studentName("Thabo Mokoena")
                    .semester(1)
                    .year(2026)
                    .timetable(new HashMap<>())
                    .totalCredits(32)
                    .build();

            when(timetableService.getStudentTimetable(1L, 1, 2026))
                    .thenReturn(timetableResponse);

            // When/Then
            mockMvc.perform(get("/api/v1/registrations/student/1/timetable")
                            .param("semester", "1")
                            .param("year", "2026"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.studentName").value("Thabo Mokoena"))
                    .andExpect(jsonPath("$.totalCredits").value(32));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/registrations/validate")
    @WithMockUser
    class ValidateRegistration {

        @Test
        @DisplayName("Should return validation result")
        void shouldReturnValidationResult() throws Exception {
            // Given
            when(registrationService.validateRegistration(1L, 1L))
                    .thenReturn(ValidationResult.success());

            // When/Then
            mockMvc.perform(get("/api/v1/registrations/validate")
                            .param("studentId", "1")
                            .param("moduleId", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.valid").value(true));
        }
    }
}
