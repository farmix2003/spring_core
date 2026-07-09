package farmix.com.spring_core.dao;
import farmix.com.spring_core.model.Training;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class TrainingDAO {

    private final SessionFactory sessionFactory;

    public Training save(Training training) {
        sessionFactory.getCurrentSession().persist(training);
        log.debug("Saved training id={}", training.getId());
        return training;
    }

    public Optional<Training> findById(Long id) {
        return Optional.ofNullable(sessionFactory.getCurrentSession().find(Training.class, id));
    }

    public void delete(Training training) {
        sessionFactory.getCurrentSession().remove(training);
        log.debug("Deleted training id={}", training.getId());
    }

    /**
     * Trainee trainings filtered by optional criteria:
     * fromDate, toDate, trainerName (first or last), trainingTypeName.
     *
     * Null parameters are ignored — only non-null criteria are applied.
     * HQL is built dynamically to avoid unnecessary WHERE clauses.
     */
    public List<Training> findTraineeTrainings(String traineeUsername,
                                               LocalDate fromDate,
                                               LocalDate toDate,
                                               String trainerName,
                                               String trainingTypeName) {
        StringBuilder hql = new StringBuilder("""
                SELECT t FROM Training t
                WHERE t.trainee.user.username = :username
                """);

        if (fromDate        != null) hql.append(" AND t.trainingDate >= :fromDate");
        if (toDate          != null) hql.append(" AND t.trainingDate <= :toDate");
        if (trainerName     != null) hql.append(
                " AND (LOWER(t.trainer.user.firstName) LIKE LOWER(:trainerName)" +
                        "   OR LOWER(t.trainer.user.lastName)  LIKE LOWER(:trainerName))");
        if (trainingTypeName != null) hql.append(
                " AND LOWER(t.trainingType.trainingTypeName) = LOWER(:trainingTypeName)");

        Query<Training> query = sessionFactory.getCurrentSession()
                .createQuery(hql.toString(), Training.class)
                .setParameter("username", traineeUsername);

        if (fromDate         != null) query.setParameter("fromDate",         fromDate);
        if (toDate           != null) query.setParameter("toDate",           toDate);
        if (trainerName      != null) query.setParameter("trainerName",      "%" + trainerName + "%");
        if (trainingTypeName != null) query.setParameter("trainingTypeName", trainingTypeName);

        return query.list();
    }

    /**
     * Trainer trainings filtered by optional criteria:
     * fromDate, toDate, traineeName (first or last).
     */
    public List<Training> findTrainerTrainings(String trainerUsername,
                                               LocalDate fromDate,
                                               LocalDate toDate,
                                               String traineeName) {
        StringBuilder hql = getStringBuilder(fromDate, toDate, traineeName);

        Query<Training> query = sessionFactory.getCurrentSession()
                .createQuery(hql.toString(), Training.class)
                .setParameter("username", trainerUsername);

        if (fromDate    != null) query.setParameter("fromDate",    fromDate);
        if (toDate      != null) query.setParameter("toDate",      toDate);
        if (traineeName != null) query.setParameter("traineeName", "%" + traineeName + "%");

        return query.list();
    }

    private static @NonNull StringBuilder getStringBuilder(LocalDate fromDate, LocalDate toDate, String traineeName) {
        StringBuilder hql = new StringBuilder("""
                SELECT t FROM Training t
                WHERE t.trainer.user.username = :username
                """);

        if (fromDate != null) hql.append(" AND t.trainingDate >= :fromDate");
        if (toDate != null) hql.append(" AND t.trainingDate <= :toDate");
        if (traineeName != null) hql.append(
                " AND (LOWER(t.trainee.user.firstName) LIKE LOWER(:traineeName)" +
                        "   OR LOWER(t.trainee.user.lastName)  LIKE LOWER(:traineeName))");
        return hql;
    }
}
