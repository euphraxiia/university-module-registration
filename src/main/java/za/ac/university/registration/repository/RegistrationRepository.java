package za.ac.university.registration.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Registration;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.model.enums.RegistrationStatus;

import java.util.List;

/**
 * Repository for Registration entities
 * Demonstrates Spring Data JPA query derivation and custom JPQL queries
 */
@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    List<Registration> findByStudentAndStatus(Student student, RegistrationStatus status);

    List<Registration> findByStudentIdAndSemesterAndYear(Long studentId, Integer semester, Integer year);

    boolean existsByStudentAndModuleAndSemesterAndYear(
            Student student, Module module, Integer semester, Integer year);

    @Query("SELECT COUNT(r) FROM Registration r WHERE r.module = :module AND r.status = :status")
    long countByModuleAndStatus(@Param("module") Module module, @Param("status") RegistrationStatus status);

    @Query("SELECT r FROM Registration r " +
            "JOIN FETCH r.module m " +
            "JOIN FETCH m.timetableSlots " +
            "WHERE r.student = :student AND r.status = :status")
    List<Registration> findByStudentWithTimetable(
            @Param("student") Student student, @Param("status") RegistrationStatus status);

    @Query("SELECT r FROM Registration r " +
            "WHERE r.student = :student " +
            "AND r.status = 'CONFIRMED' " +
            "AND EXISTS (" +
            "  SELECT 1 FROM Timetable t1 " +
            "  WHERE t1.module = r.module " +
            "  AND EXISTS (" +
            "    SELECT 1 FROM Timetable t2 " +
            "    WHERE t2.module = :newModule " +
            "    AND t1.dayOfWeek = t2.dayOfWeek " +
            "    AND ((t1.startTime < t2.endTime AND t1.endTime > t2.startTime))" +
            "  )" +
            ")")
    List<Registration> findClashingRegistrations(
            @Param("student") Student student, @Param("newModule") Module newModule);

    List<Registration> findByModuleAndStatus(Module module, RegistrationStatus status);
}
