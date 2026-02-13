package za.ac.university.registration.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Represents a student's position on a module's waiting list
 * Demonstrates queue-like behaviour for capacity management
 */
@Entity
@Table(name = "waitlist",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_waitlist_student_module",
                columnNames = {"student_id", "module_id", "semester", "\"year\""}
        ),
        indexes = {
                @Index(name = "idx_waitlist_module", columnList = "module_id"),
                @Index(name = "idx_waitlist_position", columnList = "position")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Waitlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    @Column(nullable = false)
    private Integer semester;

    @Column(name = "\"year\"", nullable = false)
    private Integer year;

    @Column(nullable = false)
    private Integer position;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime addedDate = LocalDateTime.now();

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * Deactivate this waitlist entry (e.g. when the student has been offered a spot
     * or has cancelled their waitlist request)
     */
    public void deactivate() {
        this.isActive = false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Waitlist waitlist = (Waitlist) o;
        return id != null && id.equals(waitlist.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Waitlist{" +
                "position=" + position +
                ", semester=" + semester +
                ", year=" + year +
                ", isActive=" + isActive +
                '}';
    }
}
