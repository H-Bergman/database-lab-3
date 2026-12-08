import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
public class Instructor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    private Integer id;

    @Column
    private String name;

    @Column(name = "phone")
    private String phonenumber;

    @OneToMany(mappedBy = "instructor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkoutClass> classes = new ArrayList<>();

    public Instructor() {}
    public Instructor(String name, String phonenumber) {
        this.name = name;
        this.phonenumber = phonenumber;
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

    public String getPhonenumber() {
        return phonenumber;
    }
    public void setPhonenumber(String phonenumber) {
        this.phonenumber = phonenumber;
    }

    public List<WorkoutClass> getClasses() {
        return classes;
    }
    public void addClass(WorkoutClass workoutClass) {
        classes.add(workoutClass);
        workoutClass.setInstructor(this);
    }

    @Override
    public String toString() {
        return "ID: " +  id
                + " | Name: " + name
                + " | Phone Number: " + phonenumber;
    }
}
