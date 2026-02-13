package za.ac.university.registration.model;

import jakarta.persistence.*;
import lombok.*;
import za.ac.university.registration.model.enums.RegistrationStatus;

import java.util.Set;

/**
 * Represents prerequisite requirements between modules
 * Demonstrates relationships and business rules for academic prerequisites
 */
@Entity
@Table(name = "prerequisites",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_module_required",
                columnNames = {"module_id", "required_module_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prerequisite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "required_module_id", nullable = false)
    private Module requiredModule;

    @Column
    @Builder.Default
    private Integer minimumMark = 50;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isCorequisite = false;

    /**
     * Check if this prerequisite is met based on the student's registration history
     * A prerequisite is met if the student has a confirmed registration for the required
     * module with a final mark at or above the minimum requirement
     *
     * @param studentRegistrations the student's registration history
     * @return true if the prerequisite is satisfied
     */
    public boolean isMetBy(Set<Registration> studentRegistrations) {
        if (studentRegistrations == null || studentRegistrations.isEmpty()) {
            return false;
        }

        return studentRegistrations.stream()
                .filter(r -> r.getModule().equals(this.requiredModule))
                .filter(r -> r.getStatus() == RegistrationStatus.CONFIRMED)
                .anyMatch(r -> r.getFinalMark() != null && r.getFinalMark() >= minimumMark);
    }

    /**
     * Check if this is a co-requisite (can be taken at the same time)
     */
    public boolean isCorequisiteRequirement() {
        return Boolean.TRUE.equals(isCorequisite);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Prerequisite that = (Prerequisite) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Prerequisite{" +
                "module=" + (module != null ? module.getModuleCode() : "null") +
                ", requiredModule=" + (requiredModule != null ? requiredModule.getModuleCode() : "null") +
                ", minimumMark=" + minimumMark +
                ", isCorequisite=" + isCorequisite +
                '}';
    }
}
