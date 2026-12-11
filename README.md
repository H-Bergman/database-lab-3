# Inlämning 3: JPA-CRUD


## Database

### sql/create.sql

```sql
DROP DATABASE IF EXISTS gymdb;
CREATE DATABASE gymdb;
USE gymdb;

CREATE TABLE instructor (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    phone VARCHAR(15) UNIQUE
);

CREATE TABLE workout_class (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    weekday VARCHAR(255) NOT NULL,
    start_time TIME NOT NULL,
    max_spots INT NOT NULL CHECK (max_spots > 0),
    instructor_id INT NOT NULL,
    CONSTRAINT fk_inst FOREIGN KEY (instructor_id) REFERENCES instructor(id)
);

CREATE TABLE member (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE booking (
    member_id INT,
    class_id INT,
    CONSTRAINT fk_member FOREIGN KEY (member_id) REFERENCES member(id),
    CONSTRAINT fk_class FOREIGN KEY (class_id) REFERENCES workout_class(id),
    CONSTRAINT pk_booking PRIMARY KEY (member_id, class_id)
);

INSERT INTO instructor (name, phone) VALUES ('Bob', '070-111 11 11');
INSERT INTO instructor (name, phone) VALUES ('Max', '070-222 22 22');
INSERT INTO instructor (name, phone) VALUES ('Lisa', '070-333 33 33');

INSERT INTO member (name, email) VALUES ('Fintan', 'Fintan@gmail.com');
INSERT INTO member (name, email) VALUES ('Jorge', 'Jorge@gmail.com');
INSERT INTO member (name, email) VALUES ('Aditya', 'Aditya@gmail.com');

INSERT INTO workout_class (name, weekday, start_time, max_spots, instructor_id) VALUES ('Cardio', 'Monday', '10:00', 5, 1);
INSERT INTO workout_class (name, weekday, start_time, max_spots, instructor_id) VALUES ('Strength', 'Tuesday', '09:00', 10, 3);
INSERT INTO workout_class (name, weekday, start_time, max_spots, instructor_id) VALUES ('Flexibility', 'Wednesday', '11:30', 15, 1);
INSERT INTO workout_class (name, weekday, start_time, max_spots, instructor_id) VALUES ('Core', 'Monday', '13:00', 20, 3);

INSERT INTO booking (member_id, class_id) VALUES (1, 2);
INSERT INTO booking (member_id, class_id) VALUES (1, 4);
INSERT INTO booking (member_id, class_id) VALUES (2, 1);
INSERT INTO booking (member_id, class_id) VALUES (2, 3);
INSERT INTO booking (member_id, class_id) VALUES (3, 2);
INSERT INTO booking (member_id, class_id) VALUES (3, 4);
```

## SQL queries

### Classes on a given weekday, sorted by start_time

```sql
SELECT * FROM workout_class WHERE weekday = 'Monday' ORDER BY start_time;
```

Answer:

```
+----+--------+---------+------------+-----------+---------------+
| id | name   | weekday | start_time | max_spots | instructor_id |
+----+--------+---------+------------+-----------+---------------+
|  1 | Cardio | Monday  | 10:00:00   |         5 |             1 |
|  4 | Core   | Monday  | 13:00:00   |        20 |             3 |
+----+--------+---------+------------+-----------+---------------+
```

### Classes with instructor name

```sql
SELECT c.name, c.weekday, c.start_time, i.name AS instructor FROM workout_class c JOIN instructor i ON c.instructor_id = i.id;
```

Answer:

```
+-------------+-----------+------------+------------+
| name        | weekday   | start_time | instructor |
+-------------+-----------+------------+------------+
| Cardio      | Monday    | 10:00:00   | Bob        |
| Strength    | Tuesday   | 09:00:00   | Lisa       |
| Flexibility | Wednesday | 11:30:00   | Bob        |
| Core        | Monday    | 13:00:00   | Lisa       |
+-------------+-----------+------------+------------+
```

### Classes per instructor

```sql
SELECT i.name, COUNT(c.id) AS class_count FROM instructor i LEFT JOIN workout_class c on i.id = c.instructor_id GROUP BY i.id, i.name;
```

Answer:

```
+------+-------------+
| name | class_count |
+------+-------------+
| Bob  |           2 |
| Max  |           0 |
| Lisa |           2 |
+------+-------------+
```

### Instructors without classes

```sql
SELECT name FROM instructor WHERE id NOT IN (SELECT instructor_id FROM workout_class);
```

Answer:

```
+------+
| name |
+------+
| Max  |
+------+
```

### Bookings per class (Query for VG part)

```sql
SELECT c.name, COUNT(b.member_id) AS bookings FROM workout_class c LEFT JOIN booking b on c.id = b.class_id GROUP BY c.id, c.name;
```

Answer:

```
+-------------+----------+
| name        | bookings |
+-------------+----------+
| Cardio      |        1 |
| Strength    |        2 |
| Flexibility |        1 |
| Core        |        2 |
+-------------+----------+
```

## Java code

### Instructor.java

```java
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
```

### WorkoutClass.java

```java
import jakarta.persistence.*;

import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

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

    @ManyToMany(mappedBy = "classes")
    private Set<Member> members = new HashSet<>();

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

    public Set<Member> getMembers() {
        return members;
    }
    public void addMember(Member member) {
        this.members.add(member);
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
```

### Member.java

```java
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
```

### WorkoutClassRepository.java

```java
import jakarta.persistence.*;
import java.util.List;

public class WorkoutClassRepository {

    private final EntityManagerFactory emf;

    public WorkoutClassRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public WorkoutClass create(WorkoutClass workoutClass) {
        try (EntityManager em = emf.createEntityManager()) {
            var transaction = em.getTransaction();
            try {
                transaction.begin();
                em.persist(workoutClass);
                transaction.commit();
                return workoutClass;
            } catch (Exception ex) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw ex;
            }
        }
    }

    public WorkoutClass findById(int id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(WorkoutClass.class, id);
        }
    }

    public List<WorkoutClass> findAll() {
        String jpql = "SELECT c FROM WorkoutClass c";
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(jpql, WorkoutClass.class).getResultList();
        }
    }

    public WorkoutClass update(WorkoutClass workoutClass) {
        try (EntityManager em = emf.createEntityManager()) {
            var transaction = em.getTransaction();
            try {
                transaction.begin();
                var result = em.merge(workoutClass);
                transaction.commit();
                return result;
            } catch (Exception e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    public void delete(int id) {
        try (EntityManager em = emf.createEntityManager()) {
            WorkoutClass workoutClass = em.find(WorkoutClass.class, id);
            if (workoutClass == null) {
                IO.println("WorkoutClass with id " + id + " not found");
                return;
            }
            var transaction = em.getTransaction();
            try {
                transaction.begin();
                em.remove(workoutClass);
                transaction.commit();
            } catch (Exception ex) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw ex;
            }
        }
    }

    public List<WorkoutClass> findByWeekday(String weekday) {
        String jpql = "SELECT c FROM WorkoutClass c WHERE c.weekday = :weekday ORDER BY c.startTime";
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(jpql, WorkoutClass.class).setParameter("weekday", weekday).getResultList();
        }
    }
}
```

### MemberRepository.java

```java
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class MemberRepository {
    private final EntityManagerFactory emf;

    public MemberRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public Member findById(int id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(Member.class, id);
        }
    }

    public List<Member> findAll() {
        String jpql = "SELECT m FROM Member m";
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(jpql, Member.class).getResultList();
        }
    }

    public void createBooking(int memberId, int classId) {
        try (EntityManager em = emf.createEntityManager()) {
            Member member = em.find(Member.class, memberId);
            if (member == null) {
                IO.println("Member " + memberId + " not found");
                return;
            }
            WorkoutClass workoutClass = em.find(WorkoutClass.class, classId);
            if (workoutClass == null) {
                IO.println("Class " + classId + " not found");
                return;
            }
            var transaction = em.getTransaction();
            try {
                transaction.begin();
                if (!member.getClasses().contains(workoutClass)) {
                    member.addClass(workoutClass);
                }
                transaction.commit();
            } catch (Exception ex) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw ex;
            }
        }
    }

    public List<WorkoutClass> findClassesByMemberId(int memberId) {
        String jpql = "SELECT c FROM Member m JOIN m.classes c WHERE m.id = :memberId";
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(jpql, WorkoutClass.class).setParameter("memberId", memberId).getResultList();
        }
    }

    public List<Member> findMembersFromClassId(int classId) {
        String jpql = "SELECT m FROM Member m JOIN m.classes c WHERE c.id = :classId";
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(jpql, Member.class).setParameter("classId", classId).getResultList();
        }
    }
}
```

### Main.java

```java
import jakarta.persistence.*;

import java.time.LocalTime;
import java.util.List;

public class Main {

    static void main() {
        PersistenceConfiguration pConf = new PersistenceConfiguration("mysql")
                .managedClass(Instructor.class)
                .managedClass(WorkoutClass.class)
                .managedClass(Member.class)
                .property("jakarta.persistence.jdbc.url", System.getenv("MYSQL_URL"))
                .property("jakarta.persistence.jdbc.user", System.getenv("MYSQL_USERNAME"))
                .property("jakarta.persistence.jdbc.password", System.getenv("MYSQL_PASSWORD"))
                .property("hibernate.show_sql", "true")
                .property("hibernate.format_sql", "true");

        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory(pConf)) {
            WorkoutClassRepository repo = new WorkoutClassRepository(emf);
            MemberRepository memberRepo = new MemberRepository(emf);

            /* - ↓ - WorkoutClassRepository - ↓ - */

            // Create
            WorkoutClass createClass = repo.create(new WorkoutClass("Back workout", "Tuesday", LocalTime.of(11,0), 15, getInstructor(emf)));
            IO.println();
            IO.println("Created Workout class: " + createClass);
            IO.println("────────────────────────────");

            // FindById
            WorkoutClass findByIdClass = repo.findById(createClass.getId());
            IO.println();
            IO.println("Found Workout class by ID: " + findByIdClass);
            IO.println("────────────────────────────");

            // FindAll
            List<WorkoutClass> allClasses = repo.findAll();
            IO.println();
            IO.println("All Workout classes found: ");
            allClasses.forEach(IO::println);
            IO.println("────────────────────────────");

            // FindByWeekday
            List<WorkoutClass> weekdayClasses = repo.findByWeekday("Tuesday");
            IO.println();
            IO.println("All Workout classes on Tuesday found: ");
            weekdayClasses.forEach(IO::println);
            IO.println("────────────────────────────");

            // Update
            createClass.setMaxSpots(20);
            WorkoutClass updateClass = repo.update(createClass);
            IO.println();
            IO.println("Updated Workout class: " + updateClass);
            IO.println("────────────────────────────");

            // Delete
            repo.delete(createClass.getId());
            IO.println("\nDeleted Workout class with ID: " + createClass.getId() +
                    "\nFind after delete: " + repo.findById(createClass.getId()));
            IO.println("────────────────────────────");


            /* - ↓ - MemberRepository - ↓ - */

            // FindAll
            List<Member> members = memberRepo.findAll();
            IO.println();
            IO.println("All Members found: ");
            members.forEach(IO::println);
            IO.println("────────────────────────────");

            // CreateBooking + FindClassesByMemberId
            List<WorkoutClass> classesBefore = memberRepo.findClassesByMemberId(1);
            IO.println();
            IO.println("Found Workout classes before createBooking: ");
            classesBefore.forEach(IO::println);
            memberRepo.createBooking(1, 1);
            List<WorkoutClass> classesAfter = memberRepo.findClassesByMemberId(1);
            IO.println();
            IO.println("Found Workout classes after createBooking: ");
            classesAfter.forEach(IO::println);
            IO.println("────────────────────────────");

            // FindMembersFromClassId
            List<Member> membersFound = memberRepo.findMembersFromClassId(1);
            IO.println();
            IO.println("Found Members from class: ");
            membersFound.forEach(IO::println);
            IO.println("────────────────────────────");
        }
    }

    private static Instructor getInstructor(EntityManagerFactory emf) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(Instructor.class, 1);
        }
    }
}
```