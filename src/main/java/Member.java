import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "member")
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    private Integer id;

    @Column
    private String name;

    @Column
    private String email;

    @ManyToMany()
    @JoinTable(name = "booking", joinColumns = @JoinColumn(name = "member_id"), inverseJoinColumns = @JoinColumn(name = "class_id"))
    private Set<WorkoutClass> classes = new HashSet<>();


    public Member() {}
    public Member(String name, String email) {
        this.name = name;
        this.email = email;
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

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public Set<WorkoutClass> getClasses() {
        return classes;
    }
    public void addClass(WorkoutClass workoutClass) {
        classes.add(workoutClass);
        workoutClass.addMember(this);
    }

    @Override
    public String toString() {
        return "ID: " + id
                + " | Name: " + name
                + " | Email: " + email;
    }
}
