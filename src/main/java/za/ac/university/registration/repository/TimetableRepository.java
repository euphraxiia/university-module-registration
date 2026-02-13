package za.ac.university.registration.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.Timetable;
import za.ac.university.registration.model.enums.DayOfWeek;

import java.util.List;

/**
 * Repository for Timetable entities
 */
@Repository
public interface TimetableRepository extends JpaRepository<Timetable, Long> {

    List<Timetable> findByModule(Module module);

    List<Timetable> findByModuleId(Long moduleId);

    List<Timetable> findByDayOfWeek(DayOfWeek dayOfWeek);

    void deleteByModuleId(Long moduleId);
}
