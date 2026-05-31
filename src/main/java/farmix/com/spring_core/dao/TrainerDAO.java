package farmix.com.spring_core.dao;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class TrainerDAO {

    private final SessionFactory sessionFactory;

    public farmix.com.spring_core.model.Trainer save(farmix.com.spring_core.model.Trainer trainer) {
        sessionFactory.getCurrentSession().persist(trainer);
        log.debug("Saved trainer id={}", trainer.getId());
        return trainer;
    }

    public Optional<farmix.com.spring_core.model.Trainer> findById(Long id) {
        return Optional.ofNullable(
                sessionFactory.getCurrentSession().find(farmix.com.spring_core.model.Trainer.class, id));
    }

    public Optional<farmix.com.spring_core.model.Trainer> findByUsername(String username) {
        return sessionFactory.getCurrentSession()
                .createQuery(
                        "SELECT t FROM Trainer t JOIN t.user u WHERE u.username = :username",
                        farmix.com.spring_core.model.Trainer.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    /**
     * Returns active trainers who are not yet assigned to the given trainee.
     */
    public List<farmix.com.spring_core.model.Trainer> findNotAssignedToTrainee(String traineeUsername) {
        return sessionFactory.getCurrentSession()
                .createQuery("""
                    SELECT t FROM Trainer t
                    WHERE t.user.isActive = true
                      AND t NOT IN (
                          SELECT tr FROM Trainee tn JOIN tn.trainers tr
                          WHERE tn.user.username = :username
                      )
                    """, farmix.com.spring_core.model.Trainer.class)
                .setParameter("username", traineeUsername)
                .list();
    }

    public List<farmix.com.spring_core.model.Trainer> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT t FROM Trainer t", farmix.com.spring_core.model.Trainer.class)
                .list();
    }

    public void delete(farmix.com.spring_core.model.Trainer trainer) {
        sessionFactory.getCurrentSession().remove(trainer);
        log.debug("Deleted trainer id={}", trainer.getId());
    }
}