package za.ac.university.registration.model;

import jakarta.persistence.*;
import lombok.*;
import za.ac.university.registration.model.enums.ModuleLevel;
import za.ac.university.registration.model.enums.RegistrationStatus;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents a student in the university system
 * Demonstrates encapsulation, data validation, and business logic within the entity
 */
@Entity
@Table(name = "students", indexes = {
        @Index(name = "idx_student_number", columnList = "studentNumber"),
        @Index(name = "idx_student_email", columnList = "email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 10)
    private String studentNumber;

    @Column(nullable = false, length = 50)
    private String firstName;

    @Column(nullable = false, length = 50)
    private String lastName;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModuleLevel currentLevel;

    @Column(nullable = false)
    @Builder.Default
    private Integer maxCreditsPerSemester = 72;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Registration> registrations = new HashSet<>();

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Waitlist> waitlistEntries = new HashSet<>();

    @Version
    private Long version;

    /**
     * Work out the total credits currently registered for in confirmed registrations
     */
    public int calculateCurrentCredits() {
        return registrations.stream()
                .filter(r -> r.getStatus() == RegistrationStatus.CONFIRMED)
                .mapToInt(r -> r.getModule().getCredits())
                .sum();
    }

    /**
     * Check if the student can still register for more credits
     *
     * @param additionalCredits the number of extra credits to add
     * @return true if the student has room for the additional credits
     */
    public boolean canRegisterForCredits(int additionalCredits) {
        return calculateCurrentCredits() + additionalCredits <= maxCreditsPerSemester;
    }

    /**
     * Get the student's full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Custom setter with validation for maxCreditsPerSemester
     * Demonstrates defensive programming
     */
    public void setMaxCreditsPerSemester(Integer credits) {
        if (credits != null && (credits < 0 || credits > 144)) {
            throw new IllegalArgumentException("Credits must be between 0 and 144");
        }
        this.maxCreditsPerSemester = credits;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return id != null && id.equals(student.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentNumber='" + studentNumber + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", currentLevel=" + currentLevel +
                '}';
    }
}
