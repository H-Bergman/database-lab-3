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
