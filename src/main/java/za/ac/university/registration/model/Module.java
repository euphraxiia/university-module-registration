package za.ac.university.registration.model;

import jakarta.persistence.*;
import lombok.*;
import za.ac.university.registration.model.enums.ModuleLevel;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents a university module
 * Demonstrates composition, business logic within entities, and thread safety
 */
@Entity
@Table(name = "modules", indexes = {
        @Index(name = "idx_module_code", columnList = "moduleCode"),
        @Index(name = "idx_module_level", columnList = "level")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Module {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 10)
    private String moduleCode;

    @Column(nullable = false, length = 100)
    private String moduleName;

    @Column(nullable = false)
    private Integer credits;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModuleLevel level;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lecturer_id")
    private Lecturer lecturer;

    @Column(nullable = false)
    @Builder.Default
    private Integer maxCapacity = 100;

    @Column(nullable = false)
    @Builder.Default
    private Integer currentEnrolment = 0;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private Integer semester = 1;

    @Column(name = "\"year\"", nullable = false)
    @Builder.Default
    private Integer year = 2026;

    @Column
    @Builder.Default
    private Integer minimumGradeRequirement = 0;

    @OneToMany(mappedBy = "module", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Timetable> timetableSlots = new HashSet<>();

    @OneToMany(mappedBy = "module", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Prerequisite> prerequisites = new HashSet<>();

    @OneToMany(mappedBy = "requiredModule", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Prerequisite> requiredFor = new HashSet<>();

    @Version
    private Long version;

    /**
     * Check if the module still has space for more students
     */
    public boolean hasAvailableSpace() {
        return currentEnrolment < maxCapacity;
    }

    /**
     * Work out how many spots are left in the module
     */
    public int getAvailableSpots() {
        return Math.max(0, maxCapacity - currentEnrolment);
    }

    /**
     * Increase enrolment count in a thread-safe manner
     * Demonstrates the synchronized keyword for concurrency control
     */
    public synchronized void incrementEnrolment() {
        if (!hasAvailableSpace()) {
            throw new IllegalStateException("Module " + moduleCode + " is already at full capacity");
        }
        this.currentEnrolment++;
    }

    /**
     * Decrease enrolment count in a thread-safe manner
     */
    public synchronized void decrementEnrolment() {
        if (currentEnrolment > 0) {
            this.currentEnrolment--;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Module module = (Module) o;
        return id != null && id.equals(module.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Module{" +
                "moduleCode='" + moduleCode + '\'' +
                ", moduleName='" + moduleName + '\'' +
                ", credits=" + credits +
                ", level=" + level +
                '}';
    }
}
