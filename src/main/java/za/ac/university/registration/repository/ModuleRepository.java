package za.ac.university.registration.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.enums.ModuleLevel;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Module entities
 */
@Repository
public interface ModuleRepository extends JpaRepository<Module, Long> {

    Optional<Module> findByModuleCode(String moduleCode);

    List<Module> findByLevel(ModuleLevel level);

    List<Module> findBySemesterAndYear(Integer semester, Integer year);

    boolean existsByModuleCode(String moduleCode);

    @Query("SELECT m FROM Module m WHERE m.currentEnrolment < m.maxCapacity AND m.semester = :semester AND m.year = :year")
    List<Module> findAvailableModules(@Param("semester") Integer semester, @Param("year") Integer year);

    @Query("SELECT m FROM Module m WHERE LOWER(m.moduleName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(m.moduleCode) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Module> searchModules(@Param("keyword") String keyword);
}
