package za.ac.university.registration.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import za.ac.university.registration.dto.ValidationResult;
import za.ac.university.registration.model.enums.ModuleLevel;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Prerequisite;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.model.Timetable;
import za.ac.university.registration.service.impl.ValidationServiceImpl;
import za.ac.university.registration.validation.*;

import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ValidationServiceImpl
 * Tests all validation rules: credit limits, timetable clashes,
 * prerequisites, capacity, and registration periods
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Validation Service Tests")
class ValidationServiceTest {

    @Mock
    private CreditLimitValidator creditLimitValidator;

    @Mock
    private TimetableValidator timetableValidator;

    @Mock
    private PrerequisiteValidator prerequisiteValidator;

    @Mock
    private CapacityValidator capacityValidator;

    @Mock
    private RegistrationPeriodValidator registrationPeriodValidator;

    @InjectMocks
    private ValidationServiceImpl validationService;

    private Student testStudent;
    private Module testModule;

    @BeforeEach
    void setUp() {
        testStudent = Student.builder()
                .id(1L)
                .studentNumber("u12345678")
                .firstName("Thabo")
                .lastName("Mokoena")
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
    @DisplayName("Credit Limit Validation")
    class CreditLimitValidation {

        @Test
        @DisplayName("Should pass validation when within credit limit")
        void shouldPassWhenWithinCreditLimit() {
            // Given
            when(registrationPeriodValidator.isRegistrationOpen(anyInt(), anyInt())).thenReturn(true);
            when(registrationPeriodValidator.hasLateFee(anyInt(), anyInt())).thenReturn(false);
            when(creditLimitValidator.canRegisterForCredits(any(), anyInt())).thenReturn(true);
            when(timetableValidator.findClashes(any(), any())).thenReturn(Collections.emptyList());
            when(prerequisiteValidator.checkPrerequisites(any(), any())).thenReturn(Collections.emptyList());
            when(capacityValidator.hasCapacity(any())).thenReturn(true);

            // When
            ValidationResult result = validationService.validateRegistration(testStudent, testModule, 1, 2026);

            // Then
            assertThat(result.isValid()).isTrue();
            assertThat(result.getErrors()).isEmpty();
        }

        @Test
        @DisplayName("Should fail validation when credit limit exceeded")
        void shouldFailWhenCreditLimitExceeded() {
            // Given
            when(registrationPeriodValidator.isRegistrationOpen(anyInt(), anyInt())).thenReturn(true);
            when(creditLimitValidator.canRegisterForCredits(any(), anyInt())).thenReturn(false);
            when(timetableValidator.findClashes(any(), any())).thenReturn(Collections.emptyList());
            when(prerequisiteValidator.checkPrerequisites(any(), any())).thenReturn(Collections.emptyList());
            when(capacityValidator.hasCapacity(any())).thenReturn(true);
            when(registrationPeriodValidator.hasLateFee(anyInt(), anyInt())).thenReturn(false);

            // When
            ValidationResult result = validationService.validateRegistration(testStudent, testModule, 1, 2026);

            // Then
            assertThat(result.isValid()).isFalse();
            assertThat(result.getErrors()).anyMatch(e -> e.contains("credit"));
        }
    }

    @Nested
    @DisplayName("Timetable Clash Validation")
    class TimetableClashValidation {

        @Test
        @DisplayName("Should fail validation when timetable clash exists")
        void shouldFailWhenTimetableClashExists() {
            // Given
            Timetable clashingSlot = Timetable.builder()
                    .module(testModule)
                    .dayOfWeek(za.ac.university.registration.model.enums.DayOfWeek.MONDAY)
                    .startTime(LocalTime.of(10, 0))
                    .endTime(LocalTime.of(12, 0))
                    .venue("IT 4-1")
                    .build();

            when(registrationPeriodValidator.isRegistrationOpen(anyInt(), anyInt())).thenReturn(true);
            when(creditLimitValidator.canRegisterForCredits(any(), anyInt())).thenReturn(true);
            when(timetableValidator.findClashes(any(), any()))
                    .thenReturn(List.of(clashingSlot));
            when(prerequisiteValidator.checkPrerequisites(any(), any())).thenReturn(Collections.emptyList());
            when(capacityValidator.hasCapacity(any())).thenReturn(true);
            when(registrationPeriodValidator.hasLateFee(anyInt(), anyInt())).thenReturn(false);

            // When
            ValidationResult result = validationService.validateRegistration(testStudent, testModule, 1, 2026);

            // Then
            assertThat(result.isValid()).isFalse();
            assertThat(result.getErrors()).anyMatch(e -> e.toLowerCase().contains("clash") || e.toLowerCase().contains("timetable"));
        }

        @Test
        @DisplayName("Should pass validation when no timetable clashes")
        void shouldPassWhenNoClashes() {
            // Given
            when(registrationPeriodValidator.isRegistrationOpen(anyInt(), anyInt())).thenReturn(true);
            when(creditLimitValidator.canRegisterForCredits(any(), anyInt())).thenReturn(true);
            when(timetableValidator.findClashes(any(), any())).thenReturn(Collections.emptyList());
            when(prerequisiteValidator.checkPrerequisites(any(), any())).thenReturn(Collections.emptyList());
            when(capacityValidator.hasCapacity(any())).thenReturn(true);
            when(registrationPeriodValidator.hasLateFee(anyInt(), anyInt())).thenReturn(false);

            // When
            ValidationResult result = validationService.validateRegistration(testStudent, testModule, 1, 2026);

            // Then
            assertThat(result.isValid()).isTrue();
        }
    }

    @Nested
    @DisplayName("Prerequisite Validation")
    class PrerequisiteValidation {

        @Test
        @DisplayName("Should fail when prerequisites are not met")
        void shouldFailWhenPrerequisitesNotMet() {
            // Given
            Module prerequisiteModule = Module.builder()
                    .moduleCode("COS110")
                    .moduleName("Program Design")
                    .build();

            Prerequisite unmetPrereq = Prerequisite.builder()
                    .requiredModule(prerequisiteModule)
                    .build();

            when(registrationPeriodValidator.isRegistrationOpen(anyInt(), anyInt())).thenReturn(true);
            when(creditLimitValidator.canRegisterForCredits(any(), anyInt())).thenReturn(true);
            when(timetableValidator.findClashes(any(), any())).thenReturn(Collections.emptyList());
            when(prerequisiteValidator.checkPrerequisites(any(), any())).thenReturn(List.of(unmetPrereq));
            when(capacityValidator.hasCapacity(any())).thenReturn(true);
            when(registrationPeriodValidator.hasLateFee(anyInt(), anyInt())).thenReturn(false);

            // When
            ValidationResult result = validationService.validateRegistration(testStudent, testModule, 1, 2026);

            // Then
            assertThat(result.isValid()).isFalse();
            assertThat(result.getErrors()).anyMatch(e -> e.toLowerCase().contains("prerequisite"));
        }
    }

    @Nested
    @DisplayName("Module Level Validation")
    class ModuleLevelValidation {

        @Test
        @DisplayName("Should add warning when registering for module above student level")
        void shouldWarnForHigherLevelModule() {
            // Given - SECOND_YEAR student trying to register for THIRD_YEAR module
            testModule.setLevel(ModuleLevel.THIRD_YEAR);

            when(registrationPeriodValidator.isRegistrationOpen(anyInt(), anyInt())).thenReturn(true);
            when(creditLimitValidator.canRegisterForCredits(any(), anyInt())).thenReturn(true);
            when(timetableValidator.findClashes(any(), any())).thenReturn(Collections.emptyList());
            when(prerequisiteValidator.checkPrerequisites(any(), any())).thenReturn(Collections.emptyList());
            when(capacityValidator.hasCapacity(any())).thenReturn(true);
            when(registrationPeriodValidator.hasLateFee(anyInt(), anyInt())).thenReturn(false);

            // When
            ValidationResult result = validationService.validateRegistration(testStudent, testModule, 1, 2026);

            // Then - should have an error about level (not just a warning)
            assertThat(result.getErrors()).anyMatch(e -> e.toLowerCase().contains("level"));
        }
    }

    @Nested
    @DisplayName("Registration Period Validation")
    class RegistrationPeriodValidation {

        @Test
        @DisplayName("Should fail when registration period is closed")
        void shouldFailWhenPeriodClosed() {
            // Given
            when(registrationPeriodValidator.isRegistrationOpen(anyInt(), anyInt())).thenReturn(false);
            when(creditLimitValidator.canRegisterForCredits(any(), anyInt())).thenReturn(true);
            when(timetableValidator.findClashes(any(), any())).thenReturn(Collections.emptyList());
            when(prerequisiteValidator.checkPrerequisites(any(), any())).thenReturn(Collections.emptyList());
            when(capacityValidator.hasCapacity(any())).thenReturn(true);
            when(registrationPeriodValidator.hasLateFee(anyInt(), anyInt())).thenReturn(false);

            // When
            ValidationResult result = validationService.validateRegistration(testStudent, testModule, 1, 2026);

            // Then
            assertThat(result.isValid()).isFalse();
            assertThat(result.getErrors()).anyMatch(e -> e.toLowerCase().contains("registration period") || e.toLowerCase().contains("open"));
        }
    }
}
