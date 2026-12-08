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
