import jakarta.persistence.*;

import java.time.LocalTime;

@Entity
@Table(name = "workout_class")
public class WorkoutClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    private Integer id;

    @Column
    private String name;

    @Column
    private String weekday;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "max_spots")
    private int maxSpots;

    @ManyToOne()
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;

    public WorkoutClass() {}
    public WorkoutClass(String name, String weekday, LocalTime startTime, int maxSpots, Instructor instructor) {
        this.name = name;
        this.weekday = weekday;
        this.startTime = startTime;
        this.maxSpots = maxSpots;
        this.instructor = instructor;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getWeekday() {
        return weekday;
    }
    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }

    public LocalTime getStartTime() {
        return startTime;
    }
    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public int getMaxSpots() {
        return maxSpots;
    }
    public void setMaxSpots(int maxSpots) {
        this.maxSpots = maxSpots;
    }

    public Instructor getInstructor() {
        return instructor;
    }
    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    @Override
    public String toString() {
        return "ID: " + id
                + " | Name: " + name
                + " | Weekday: " + weekday
                + " | Start: " + startTime
                + " | Max spots: " + maxSpots
                + " | Instructor: " + (instructor != null ? instructor.getName() : "none");
    }
}
