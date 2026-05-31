package farmix.com.spring_core.dao;

import farmix.com.spring_core.model.TrainingType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class TrainingTypeDAO {

    private final SessionFactory sessionFactory;

    public TrainingType save(TrainingType trainingType) {
        sessionFactory.getCurrentSession().persist(trainingType);
        return trainingType;
    }

    public Optional<TrainingType> findById(Long id) {
        return Optional.ofNullable(
                sessionFactory.getCurrentSession().find(TrainingType.class, id));
    }

    public Optional<TrainingType> findByName(String name) {
        return sessionFactory.getCurrentSession()
                .createQuery(
                        "FROM TrainingType t WHERE LOWER(t.trainingTypeName) = LOWER(:name)",
                        TrainingType.class)
                .setParameter("name", name)
                .uniqueResultOptional();
    }

    public List<TrainingType> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM TrainingType", TrainingType.class)
                .list();
    }

    public long count() {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT COUNT(t) FROM TrainingType t", Long.class)
                .uniqueResult();
    }
}