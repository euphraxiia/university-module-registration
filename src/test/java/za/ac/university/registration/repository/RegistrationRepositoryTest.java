package za.ac.university.registration.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import za.ac.university.registration.model.enums.ModuleLevel;
import za.ac.university.registration.model.enums.RegistrationStatus;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Registration;
import za.ac.university.registration.model.Student;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Repository tests using @DataJpaTest
 * Tests JPQL queries and database interactions with H2 in-memory database
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Registration Repository Tests")
class RegistrationRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    private Student testStudent;
    private Module testModule;

    @BeforeEach
    void setUp() {
        testStudent = Student.builder()
                .studentNumber("u12345678")
                .firstName("Thabo")
                .lastName("Mokoena")
                .email("thabo@tuks.co.za")
                .currentLevel(ModuleLevel.SECOND_YEAR)
                .maxCreditsPerSemester(72)
                .build();
        testStudent = entityManager.persistAndFlush(testStudent);

        testModule = Module.builder()
                .moduleCode("COS212")
                .moduleName("Data Structures and Algorithms")
                .credits(16)
                .level(ModuleLevel.SECOND_YEAR)
                .maxCapacity(150)
                .currentEnrolment(0)
                .semester(1)
                .year(2026)
                .build();
        testModule = entityManager.persistAndFlush(testModule);
    }

    @Nested
    @DisplayName("Find by Student and Semester")
    class FindByStudentAndSemester {

        @Test
        @DisplayName("Should find registrations for student in specific semester")
        void shouldFindRegistrationsForStudentInSemester() {
            // Given
            Registration registration = new Registration(testStudent, testModule, 1, 2026);
            registration.confirm();
            entityManager.persistAndFlush(registration);

            // When
            List<Registration> results = registrationRepository.findByStudentIdAndSemesterAndYear(
                    testStudent.getId(), 1, 2026);

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getModule().getModuleCode()).isEqualTo("COS212");
            assertThat(results.get(0).getStatus()).isEqualTo(RegistrationStatus.CONFIRMED);
        }

        @Test
        @DisplayName("Should return empty list for different semester")
        void shouldReturnEmptyForDifferentSemester() {
            // Given
            Registration registration = new Registration(testStudent, testModule, 1, 2026);
            entityManager.persistAndFlush(registration);

            // When
            List<Registration> results = registrationRepository.findByStudentIdAndSemesterAndYear(
                    testStudent.getId(), 2, 2026);

            // Then
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Check Existing Registration")
    class CheckExistingRegistration {

        @Test
        @DisplayName("Should return true when student is already registered for module")
        void shouldReturnTrueWhenAlreadyRegistered() {
            // Given
            Registration registration = new Registration(testStudent, testModule, 1, 2026);
            entityManager.persistAndFlush(registration);

            // When
            boolean exists = registrationRepository.existsByStudentAndModuleAndSemesterAndYear(
                    testStudent, testModule, 1, 2026);

            // Then
            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("Should return false when student is not registered for module")
        void shouldReturnFalseWhenNotRegistered() {
            // When
            boolean exists = registrationRepository.existsByStudentAndModuleAndSemesterAndYear(
                    testStudent, testModule, 1, 2026);

            // Then
            assertThat(exists).isFalse();
        }
    }

    @Nested
    @DisplayName("Count Registrations by Module and Status")
    class CountByModuleAndStatus {

        @Test
        @DisplayName("Should count confirmed registrations for a module")
        void shouldCountConfirmedRegistrations() {
            // Given
            Registration reg1 = new Registration(testStudent, testModule, 1, 2026);
            reg1.confirm();
            entityManager.persistAndFlush(reg1);

            Student otherStudent = Student.builder()
                    .studentNumber("u23456789")
                    .firstName("Naledi")
                    .lastName("Khumalo")
                    .email("naledi@tuks.co.za")
                    .currentLevel(ModuleLevel.THIRD_YEAR)
                    .maxCreditsPerSemester(72)
                    .build();
            otherStudent = entityManager.persistAndFlush(otherStudent);

            Registration reg2 = new Registration(otherStudent, testModule, 1, 2026);
            reg2.confirm();
            entityManager.persistAndFlush(reg2);

            // When
            Long count = registrationRepository.countByModuleAndStatus(testModule, RegistrationStatus.CONFIRMED);

            // Then
            assertThat(count).isEqualTo(2);
        }

        @Test
        @DisplayName("Should return zero when no registrations with given status")
        void shouldReturnZeroWhenNoRegistrations() {
            // When
            Long count = registrationRepository.countByModuleAndStatus(testModule, RegistrationStatus.CONFIRMED);

            // Then
            assertThat(count).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("Find by Student with Status")
    class FindByStudentAndStatus {

        @Test
        @DisplayName("Should find active registrations for student")
        void shouldFindActiveRegistrations() {
            // Given
            Registration reg1 = new Registration(testStudent, testModule, 1, 2026);
            reg1.confirm();
            entityManager.persistAndFlush(reg1);

            Module anotherModule = Module.builder()
                    .moduleCode("MAT201")
                    .moduleName("Linear Algebra")
                    .credits(16)
                    .level(ModuleLevel.SECOND_YEAR)
                    .maxCapacity(200)
                    .currentEnrolment(0)
                    .semester(1)
                    .year(2026)
                    .build();
            anotherModule = entityManager.persistAndFlush(anotherModule);

            Registration reg2 = new Registration(testStudent, anotherModule, 1, 2026);
            reg2.confirm();
            reg2.cancel("Dropped");
            entityManager.persistAndFlush(reg2);

            // When
            List<Registration> activeRegs = registrationRepository.findByStudentAndStatus(
                    testStudent, RegistrationStatus.CONFIRMED);

            // Then
            assertThat(activeRegs).hasSize(1);
            assertThat(activeRegs.get(0).getModule().getModuleCode()).isEqualTo("COS212");
        }
    }
}
