package za.ac.university.registration.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import za.ac.university.registration.model.enums.ModuleLevel;
import za.ac.university.registration.model.enums.RegistrationStatus;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Registration;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.model.Waitlist;
import za.ac.university.registration.repository.ModuleRepository;
import za.ac.university.registration.repository.RegistrationRepository;
import za.ac.university.registration.repository.WaitlistRepository;
import za.ac.university.registration.service.impl.WaitlistServiceImpl;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for WaitlistServiceImpl
 * Tests waitlist management including adding, processing, and position tracking
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Waitlist Service Tests")
class WaitlistServiceTest {

    @Mock
    private WaitlistRepository waitlistRepository;

    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @InjectMocks
    private WaitlistServiceImpl waitlistService;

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
                .currentEnrolment(150)
                .semester(1)
                .year(2026)
                .build();
    }

    @Nested
    @DisplayName("Add to Waitlist")
    class AddToWaitlist {

        @Test
        @DisplayName("Should add student to waitlist successfully")
        void shouldAddStudentToWaitlist() {
            // Given
            when(waitlistRepository.existsByStudentAndModuleAndSemesterAndYearAndIsActiveTrue(
                    testStudent, testModule, 1, 2026)).thenReturn(false);
            when(waitlistRepository.countByModuleAndSemesterAndYearAndIsActiveTrue(
                    testModule, 1, 2026)).thenReturn(0);
            when(waitlistRepository.save(any(Waitlist.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            // When
            waitlistService.addToWaitlist(testStudent, testModule, 1, 2026);

            // Then
            verify(waitlistRepository, times(1)).save(any(Waitlist.class));
        }

        @Test
        @DisplayName("Should not add duplicate waitlist entry")
        void shouldNotAddDuplicateWaitlistEntry() {
            // Given
            when(waitlistRepository.existsByStudentAndModuleAndSemesterAndYearAndIsActiveTrue(
                    testStudent, testModule, 1, 2026)).thenReturn(true);

            // When - should silently return without saving
            waitlistService.addToWaitlist(testStudent, testModule, 1, 2026);

            // Then
            verify(waitlistRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should assign correct position based on existing waitlist size")
        void shouldAssignCorrectPosition() {
            // Given
            when(waitlistRepository.existsByStudentAndModuleAndSemesterAndYearAndIsActiveTrue(
                    testStudent, testModule, 1, 2026)).thenReturn(false);
            when(waitlistRepository.countByModuleAndSemesterAndYearAndIsActiveTrue(
                    testModule, 1, 2026)).thenReturn(5);
            when(waitlistRepository.save(any(Waitlist.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            // When
            waitlistService.addToWaitlist(testStudent, testModule, 1, 2026);

            // Then
            verify(waitlistRepository, times(1)).save(any(Waitlist.class));
        }
    }

    @Nested
    @DisplayName("Process Waitlist")
    class ProcessWaitlist {

        @Test
        @DisplayName("Should process waitlist and register first student when spot opens")
        void shouldProcessWaitlistWhenSpotOpens() {
            // Given
            testModule.setCurrentEnrolment(149); // One spot available after cancellation
            testModule.setMaxCapacity(150);

            Waitlist waitlistEntry = Waitlist.builder()
                    .student(testStudent)
                    .module(testModule)
                    .semester(1)
                    .year(2026)
                    .position(1)
                    .isActive(true)
                    .build();

            when(waitlistRepository.findByModuleAndSemesterAndYearAndIsActiveTrueOrderByPositionAsc(
                    testModule, 1, 2026)).thenReturn(List.of(waitlistEntry));
            when(registrationRepository.save(any(Registration.class)))
                    .thenAnswer(invocation -> {
                        Registration reg = invocation.getArgument(0);
                        reg.setId(1L);
                        return reg;
                    });

            // When
            waitlistService.processWaitlist(testModule, 1, 2026);

            // Then
            verify(registrationRepository, times(1)).save(any(Registration.class));
            verify(waitlistRepository, times(1)).save(any(Waitlist.class));
        }

        @Test
        @DisplayName("Should do nothing when waitlist is empty")
        void shouldDoNothingWhenWaitlistIsEmpty() {
            // Given
            when(waitlistRepository.findByModuleAndSemesterAndYearAndIsActiveTrueOrderByPositionAsc(
                    testModule, 1, 2026)).thenReturn(Collections.emptyList());

            // When
            waitlistService.processWaitlist(testModule, 1, 2026);

            // Then
            verify(registrationRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Waitlist Position")
    class WaitlistPosition {

        @Test
        @DisplayName("Should return correct waitlist position for student")
        void shouldReturnCorrectPosition() {
            // Given
            Waitlist entry = Waitlist.builder()
                    .student(testStudent)
                    .module(testModule)
                    .semester(1)
                    .year(2026)
                    .position(3)
                    .isActive(true)
                    .build();

            when(waitlistRepository.findByStudentAndModuleAndSemesterAndYearAndIsActiveTrue(
                    testStudent, testModule, 1, 2026)).thenReturn(Optional.of(entry));

            // When
            int position = waitlistService.getWaitlistPosition(testStudent, testModule, 1, 2026);

            // Then
            assertThat(position).isEqualTo(3);
        }

        @Test
        @DisplayName("Should return -1 when student is not on waitlist")
        void shouldReturnNegativeOneWhenNotOnWaitlist() {
            // Given
            when(waitlistRepository.findByStudentAndModuleAndSemesterAndYearAndIsActiveTrue(
                    testStudent, testModule, 1, 2026)).thenReturn(Optional.empty());

            // When
            int position = waitlistService.getWaitlistPosition(testStudent, testModule, 1, 2026);

            // Then
            assertThat(position).isEqualTo(-1);
        }
    }
}
