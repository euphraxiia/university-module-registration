package za.ac.university.registration.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import za.ac.university.registration.dto.TimetableResponse;
import za.ac.university.registration.model.enums.ModuleLevel;
import za.ac.university.registration.model.enums.RegistrationStatus;
import za.ac.university.registration.model.enums.SessionType;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Registration;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.model.Timetable;
import za.ac.university.registration.repository.RegistrationRepository;
import za.ac.university.registration.repository.StudentRepository;
import za.ac.university.registration.repository.TimetableRepository;
import za.ac.university.registration.service.impl.TimetableServiceImpl;
import za.ac.university.registration.validation.TimetableValidator;

import java.time.LocalTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TimetableServiceImpl
 * Tests timetable generation and clash detection
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Timetable Service Tests")
class TimetableServiceTest {

    @Mock
    private TimetableRepository timetableRepository;

    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private TimetableValidator timetableValidator;

    @InjectMocks
    private TimetableServiceImpl timetableService;

    private Student testStudent;
    private Module module1;
    private Module module2;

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

        module1 = Module.builder()
                .id(1L)
                .moduleCode("COS212")
                .moduleName("Data Structures")
                .credits(16)
                .level(ModuleLevel.SECOND_YEAR)
                .semester(1)
                .year(2026)
                .build();

        module2 = Module.builder()
                .id(2L)
                .moduleCode("MAT201")
                .moduleName("Linear Algebra")
                .credits(16)
                .level(ModuleLevel.SECOND_YEAR)
                .semester(1)
                .year(2026)
                .build();
    }

    @Nested
    @DisplayName("Timetable Generation")
    class TimetableGeneration {

        @Test
        @DisplayName("Should generate timetable for student with registrations")
        void shouldGenerateTimetableWithRegistrations() {
            // Given
            Timetable slot1 = Timetable.builder()
                    .module(module1)
                    .dayOfWeek(za.ac.university.registration.model.enums.DayOfWeek.TUESDAY)
                    .startTime(LocalTime.of(10, 0))
                    .endTime(LocalTime.of(12, 0))
                    .venue("IT 2-21")
                    .sessionType(SessionType.LECTURE)
                    .build();

            Timetable slot2 = Timetable.builder()
                    .module(module2)
                    .dayOfWeek(za.ac.university.registration.model.enums.DayOfWeek.TUESDAY)
                    .startTime(LocalTime.of(8, 0))
                    .endTime(LocalTime.of(10, 0))
                    .venue("Natural Sciences 1")
                    .sessionType(SessionType.LECTURE)
                    .build();

            module1.setTimetableSlots(Set.of(slot1));
            module2.setTimetableSlots(Set.of(slot2));

            Registration reg1 = new Registration(testStudent, module1, 1, 2026);
            reg1.confirm();
            Registration reg2 = new Registration(testStudent, module2, 1, 2026);
            reg2.confirm();

            when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));
            when(registrationRepository.findByStudentAndStatus(any(Student.class), eq(RegistrationStatus.CONFIRMED)))
                    .thenReturn(Arrays.asList(reg1, reg2));
            when(timetableRepository.findByModule(module1)).thenReturn(List.of(slot1));
            when(timetableRepository.findByModule(module2)).thenReturn(List.of(slot2));

            // When
            TimetableResponse response = timetableService.getStudentTimetable(1L, 1, 2026);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStudentName()).contains("Thabo");
            assertThat(response.getTotalCredits()).isEqualTo(32);
        }

        @Test
        @DisplayName("Should return empty timetable for student with no registrations")
        void shouldReturnEmptyTimetableForNoRegistrations() {
            // Given
            when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));
            when(registrationRepository.findByStudentAndStatus(any(Student.class), eq(RegistrationStatus.CONFIRMED)))
                    .thenReturn(Collections.emptyList());

            // When
            TimetableResponse response = timetableService.getStudentTimetable(1L, 1, 2026);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getTotalCredits()).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("Timetable Clash Detection")
    class TimetableClashDetection {

        @Test
        @DisplayName("Should detect clash between overlapping time slots")
        void shouldDetectClashBetweenOverlappingSlots() {
            // Given - two modules on the same day at the same time
            Timetable slot1 = Timetable.builder()
                    .module(module1)
                    .dayOfWeek(za.ac.university.registration.model.enums.DayOfWeek.MONDAY)
                    .startTime(LocalTime.of(10, 0))
                    .endTime(LocalTime.of(12, 0))
                    .venue("IT 4-1")
                    .sessionType(SessionType.LECTURE)
                    .build();

            Timetable slot2 = Timetable.builder()
                    .module(module2)
                    .dayOfWeek(za.ac.university.registration.model.enums.DayOfWeek.MONDAY)
                    .startTime(LocalTime.of(11, 0))
                    .endTime(LocalTime.of(13, 0))
                    .venue("NS 1")
                    .sessionType(SessionType.LECTURE)
                    .build();

            // Verify direct Timetable.clashesWith logic
            assertThat(slot1.clashesWith(slot2)).isTrue();
        }

        @Test
        @DisplayName("Should not detect clash for non-overlapping time slots")
        void shouldNotDetectClashForNonOverlappingSlots() {
            // Given - two modules on the same day but different times
            Timetable slot1 = Timetable.builder()
                    .module(module1)
                    .dayOfWeek(za.ac.university.registration.model.enums.DayOfWeek.MONDAY)
                    .startTime(LocalTime.of(8, 0))
                    .endTime(LocalTime.of(10, 0))
                    .venue("IT 4-1")
                    .sessionType(SessionType.LECTURE)
                    .build();

            Timetable slot2 = Timetable.builder()
                    .module(module2)
                    .dayOfWeek(za.ac.university.registration.model.enums.DayOfWeek.MONDAY)
                    .startTime(LocalTime.of(10, 0))
                    .endTime(LocalTime.of(12, 0))
                    .venue("NS 1")
                    .sessionType(SessionType.LECTURE)
                    .build();

            // Then
            assertThat(slot1.clashesWith(slot2)).isFalse();
        }

        @Test
        @DisplayName("Should not detect clash for different days")
        void shouldNotDetectClashForDifferentDays() {
            // Given - two modules at the same time but different days
            Timetable slot1 = Timetable.builder()
                    .module(module1)
                    .dayOfWeek(za.ac.university.registration.model.enums.DayOfWeek.MONDAY)
                    .startTime(LocalTime.of(10, 0))
                    .endTime(LocalTime.of(12, 0))
                    .venue("IT 4-1")
                    .sessionType(SessionType.LECTURE)
                    .build();

            Timetable slot2 = Timetable.builder()
                    .module(module2)
                    .dayOfWeek(za.ac.university.registration.model.enums.DayOfWeek.TUESDAY)
                    .startTime(LocalTime.of(10, 0))
                    .endTime(LocalTime.of(12, 0))
                    .venue("NS 1")
                    .sessionType(SessionType.LECTURE)
                    .build();

            // Then
            assertThat(slot1.clashesWith(slot2)).isFalse();
        }
    }
}
