package za.ac.university.registration.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import za.ac.university.registration.dto.RegistrationResponse;
import za.ac.university.registration.dto.ValidationResult;
import za.ac.university.registration.model.enums.ModuleLevel;
import za.ac.university.registration.model.enums.RegistrationStatus;
import za.ac.university.registration.exception.*;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Registration;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.repository.ModuleRepository;
import za.ac.university.registration.repository.RegistrationRepository;
import za.ac.university.registration.repository.StudentRepository;
import za.ac.university.registration.service.impl.RegistrationServiceImpl;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RegistrationServiceImpl
 * Uses Mockito for dependency injection and mock verification
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Registration Service Tests")
class RegistrationServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private ValidationService validationService;

    @Mock
    private WaitlistService waitlistService;

    @Mock
    private TimetableService timetableService;

    @InjectMocks
    private RegistrationServiceImpl registrationService;

    private Student testStudent;
    private Module testModule;

    @BeforeEach
    void setUp() {
        testStudent = Student.builder()
                .id(1L)
                .studentNumber("u12345678")
                .firstName("Thabo")
                .lastName("Mokoena")
                .email("thabo@tuks.co.za")
                .currentLevel(ModuleLevel.SECOND_YEAR)
                .maxCreditsPerSemester(72)
                .build();

        testModule = Module.builder()
                .id(1L)
                .moduleCode("COS212")
                .moduleName("Data Structures and Algorithms")
                .credits(16)
                .level(ModuleLevel.SECOND_YEAR)
                .maxCapacity(150)
                .currentEnrolment(0)
                .semester(1)
                .year(2026)
                .build();
    }

    @Nested
    @DisplayName("Successful Registration")
    class SuccessfulRegistration {

        @Test
        @DisplayName("Should successfully register student for a module")
        void shouldRegisterStudentSuccessfully() {
            // Given
            when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));
            when(moduleRepository.findById(1L)).thenReturn(Optional.of(testModule));
            when(registrationRepository.existsByStudentAndModuleAndSemesterAndYear(any(), any(), anyInt(), anyInt()))
                    .thenReturn(false);
            when(validationService.validateRegistration(any(), any(), anyInt(), anyInt()))
                    .thenReturn(ValidationResult.success());
            when(registrationRepository.save(any(Registration.class)))
                    .thenAnswer(invocation -> {
                        Registration reg = invocation.getArgument(0);
                        reg.setId(1L);
                        return reg;
                    });

            // When
            RegistrationResponse response = registrationService.registerForModule(1L, 1L, 1, 2026);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.isSuccess()).isTrue();
            assertThat(response.isWaitlisted()).isFalse();
            assertThat(response.getModuleCode()).isEqualTo("COS212");

            verify(registrationRepository, times(1)).save(any(Registration.class));
            verify(moduleRepository, times(1)).save(any(Module.class));
        }

        @Test
        @DisplayName("Should add student to waitlist when module is full")
        void shouldAddToWaitlistWhenModuleFull() {
            // Given
            testModule.setCurrentEnrolment(150);

            when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));
            when(moduleRepository.findById(1L)).thenReturn(Optional.of(testModule));
            when(registrationRepository.existsByStudentAndModuleAndSemesterAndYear(any(), any(), anyInt(), anyInt()))
                    .thenReturn(false);
            when(validationService.validateRegistration(any(), any(), anyInt(), anyInt()))
                    .thenReturn(ValidationResult.success());
            doNothing().when(waitlistService).addToWaitlist(any(), any(), anyInt(), anyInt());

            // When
            RegistrationResponse response = registrationService.registerForModule(1L, 1L, 1, 2026);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.isWaitlisted()).isTrue();

            verify(waitlistService, times(1)).addToWaitlist(any(), any(), anyInt(), anyInt());
        }
    }

    @Nested
    @DisplayName("Validation Failures")
    class ValidationFailures {

        @Test
        @DisplayName("Should throw StudentNotFoundException when student does not exist")
        void shouldThrowStudentNotFound() {
            // Given
            when(studentRepository.findById(1L)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> registrationService.registerForModule(1L, 1L, 1, 2026))
                    .isInstanceOf(StudentNotFoundException.class);

            verify(registrationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw ModuleNotFoundException when module does not exist")
        void shouldThrowModuleNotFound() {
            // Given
            when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));
            when(moduleRepository.findById(1L)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> registrationService.registerForModule(1L, 1L, 1, 2026))
                    .isInstanceOf(ModuleNotFoundException.class);

            verify(registrationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw RegistrationException when validation fails")
        void shouldThrowWhenValidationFails() {
            // Given
            ValidationResult failedResult = ValidationResult.failure(List.of("Credit limit exceeded"));

            when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));
            when(moduleRepository.findById(1L)).thenReturn(Optional.of(testModule));
            when(registrationRepository.existsByStudentAndModuleAndSemesterAndYear(any(), any(), anyInt(), anyInt()))
                    .thenReturn(false);
            when(validationService.validateRegistration(any(), any(), anyInt(), anyInt()))
                    .thenReturn(failedResult);

            // When/Then
            assertThatThrownBy(() -> registrationService.registerForModule(1L, 1L, 1, 2026))
                    .isInstanceOf(RegistrationException.class);

            verify(registrationRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Registration Cancellation")
    class RegistrationCancellation {

        @Test
        @DisplayName("Should successfully cancel an active registration")
        void shouldCancelRegistrationSuccessfully() {
            // Given
            Registration registration = new Registration(testStudent, testModule, 1, 2026);
            registration.setId(1L);
            registration.confirm();
            testModule.setCurrentEnrolment(1);

            when(registrationRepository.findById(1L)).thenReturn(Optional.of(registration));
            when(registrationRepository.save(any(Registration.class))).thenReturn(registration);
            when(moduleRepository.save(any(Module.class))).thenReturn(testModule);

            // When
            registrationService.cancelRegistration(1L, "No longer needed");

            // Then
            verify(registrationRepository, times(1)).save(any(Registration.class));
            verify(waitlistService, times(1)).processWaitlist(any(Module.class), anyInt(), anyInt());
        }

        @Test
        @DisplayName("Should throw exception when cancelling non-existent registration")
        void shouldThrowWhenRegistrationNotFound() {
            // Given
            when(registrationRepository.findById(99L)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> registrationService.cancelRegistration(99L, "test"))
                    .isInstanceOf(RegistrationException.class);
        }
    }

    @Nested
    @DisplayName("Get Student Registrations")
    class GetStudentRegistrations {

        @Test
        @DisplayName("Should return student registrations for semester")
        void shouldReturnStudentRegistrations() {
            // Given
            Registration reg1 = new Registration(testStudent, testModule, 1, 2026);
            reg1.confirm();
            List<Registration> registrations = Collections.singletonList(reg1);

            when(registrationRepository.findByStudentIdAndSemesterAndYear(1L, 1, 2026))
                    .thenReturn(registrations);

            // When
            List<Registration> result = registrationService.getStudentRegistrations(1L, 1, 2026);

            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getModule().getModuleCode()).isEqualTo("COS212");
        }

        @Test
        @DisplayName("Should return empty list when no registrations found")
        void shouldReturnEmptyList() {
            // Given
            when(registrationRepository.findByStudentIdAndSemesterAndYear(1L, 1, 2026))
                    .thenReturn(Collections.emptyList());

            // When
            List<Registration> result = registrationService.getStudentRegistrations(1L, 1, 2026);

            // Then
            assertThat(result).isEmpty();
        }
    }
}
