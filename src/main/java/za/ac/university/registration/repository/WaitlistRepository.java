package za.ac.university.registration.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Student;
import za.ac.university.registration.model.Waitlist;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Waitlist entities
 */
@Repository
public interface WaitlistRepository extends JpaRepository<Waitlist, Long> {

    List<Waitlist> findByModuleAndSemesterAndYearAndIsActiveTrueOrderByPositionAsc(
            Module module, Integer semester, Integer year);

    Optional<Waitlist> findByStudentAndModuleAndSemesterAndYearAndIsActiveTrue(
            Student student, Module module, Integer semester, Integer year);

    boolean existsByStudentAndModuleAndSemesterAndYearAndIsActiveTrue(
            Student student, Module module, Integer semester, Integer year);

    int countByModuleAndSemesterAndYearAndIsActiveTrue(
            Module module, Integer semester, Integer year);
}
