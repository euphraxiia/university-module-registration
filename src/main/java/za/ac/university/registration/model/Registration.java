package za.ac.university.registration.model;

import jakarta.persistence.*;
import lombok.*;
import za.ac.university.registration.model.enums.RegistrationStatus;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a module registration linking a student to a module
 * Demonstrates proper object initialisation, business methods, and state management
 */
@Entity
@Table(name = "registrations",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_student_module_semester_year",
                columnNames = {"student_id", "module_id", "semester", "\"year\""}
        ),
        indexes = {
                @Index(name = "idx_registration_student", columnList = "student_id"),
                @Index(name = "idx_registration_module", columnList = "module_id"),
                @Index(name = "idx_registration_status", columnList = "status")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RegistrationStatus status;

    @Column(nullable = false)
    private Integer semester;

    @Column(name = "\"year\"", nullable = false)
    private Integer year;

    @Column(nullable = false)
    private LocalDateTime registrationDate;

    @Column
    private LocalDateTime confirmationDate;

    @Column(length = 500)
    private String cancellationReason;

    @Column
    private Integer finalMark;

    @Version
    private Long version;

    /**
     * Constructor demonstrating proper object initialisation with validation
     */
    public Registration(Student student, Module module, Integer semester, Integer year) {
        this.student = Objects.requireNonNull(student, "Student cannot be null");
        this.module = Objects.requireNonNull(module, "Module cannot be null");
        this.semester = Objects.requireNonNull(semester, "Semester cannot be null");
        this.year = Objects.requireNonNull(year, "Year cannot be null");
        this.status = RegistrationStatus.PENDING;
        this.registrationDate = LocalDateTime.now();
    }

    /**
     * Business method for confirming a registration
     * Demonstrates state transition validation
     */
    public void confirm() {
        if (this.status != RegistrationStatus.PENDING) {
            throw new IllegalStateException(
                    "Can only confirm pending registrations. Current status: " + this.status);
        }
        this.status = RegistrationStatus.CONFIRMED;
        this.confirmationDate = LocalDateTime.now();
    }

    /**
     * Business method for cancelling a registration
     * Demonstrates defensive programming with reason tracking
     */
    public void cancel(String reason) {
        if (this.status == RegistrationStatus.CANCELLED) {
            throw new IllegalStateException("Registration is already cancelled");
        }
        if (!this.status.isCancellable()) {
            throw new IllegalStateException(
                    "Cannot cancel registration with status: " + this.status);
        }
        this.status = RegistrationStatus.CANCELLED;
        this.cancellationReason = reason;
    }

    /**
     * Business method for dropping a module after the registration period
     */
    public void drop() {
        if (this.status != RegistrationStatus.CONFIRMED) {
            throw new IllegalStateException("Can only drop confirmed registrations");
        }
        this.status = RegistrationStatus.DROPPED;
    }

    /**
     * Check if the registration is currently active
     */
    public boolean isActive() {
        return status != null && status.isActive();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Registration that = (Registration) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Registration{" +
                "id=" + id +
                ", status=" + status +
                ", semester=" + semester +
                ", year=" + year +
                '}';
    }
}
