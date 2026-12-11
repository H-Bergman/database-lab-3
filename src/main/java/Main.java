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
