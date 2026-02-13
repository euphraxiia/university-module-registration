package za.ac.university.registration.model;

import jakarta.persistence.*;
import lombok.*;
import za.ac.university.registration.model.enums.DayOfWeek;
import za.ac.university.registration.model.enums.SessionType;

import java.time.LocalTime;

/**
 * Represents a timetable slot for a module
 * Demonstrates time handling and conflict detection logic
 */
@Entity
@Table(name = "timetable", indexes = {
        @Index(name = "idx_timetable_module", columnList = "module_id"),
        @Index(name = "idx_timetable_day", columnList = "dayOfWeek")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Timetable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    @Column(nullable = false, length = 50)
    private String venue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SessionType sessionType = SessionType.LECTURE;

    /**
     * Check if this slot clashes with another slot
     * Two slots clash if they are on the same day and their time ranges overlap
     *
     * @param other the other timetable slot to check against
     * @return true if there is a time clash
     */
    public boolean clashesWith(Timetable other) {
        if (other == null) {
            return false;
        }
        // Different days means no clash
        if (!this.dayOfWeek.equals(other.dayOfWeek)) {
            return false;
        }

        // Check for time overlap:
        // Two intervals [s1, e1) and [s2, e2) overlap if s1 < e2 AND s2 < e1
        return this.startTime.isBefore(other.endTime) && other.startTime.isBefore(this.endTime);
    }

    /**
     * Validation to make sure end time is after start time
     * Runs before persisting or updating the entity
     */
    @PrePersist
    @PreUpdate
    private void validateTimes() {
        if (endTime.isBefore(startTime) || endTime.equals(startTime)) {
            throw new IllegalStateException("End time must be after start time");
        }
    }

    /**
     * Get a formatted string representation of this time slot
     */
    public String getFormattedSlot() {
        return String.format("%s %s-%s at %s (%s)",
                dayOfWeek.getShortName(),
                startTime, endTime,
                venue, sessionType.getDisplayName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Timetable timetable = (Timetable) o;
        return id != null && id.equals(timetable.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Timetable{" +
                "dayOfWeek=" + dayOfWeek +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", venue='" + venue + '\'' +
                '}';
    }
}
