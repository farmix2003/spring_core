package farmix.com.spring_core.dao;
import farmix.com.spring_core.model.Trainee;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class TraineeDAO {

  private final SessionFactory sessionFactory;

  public Trainee save(Trainee trainee) {
    sessionFactory.getCurrentSession().persist(trainee);
    log.debug("Saved trainee id={}", trainee.getId());
    return trainee;
  }

  public Optional<Trainee> findById(Long id) {
    return Optional.ofNullable(
            sessionFactory.getCurrentSession().find(Trainee.class, id));
  }

  public Optional<Trainee> findByUsername(String username) {
    return sessionFactory.getCurrentSession()
            .createQuery(
                    "SELECT t FROM Trainee t JOIN t.user u WHERE u.username = :username",
                    Trainee.class)
            .setParameter("username", username)
            .uniqueResultOptional();
  }

  /**
   * Hard delete — cascades to trainings via orphanRemoval on the Trainee entity.
   */
  public void delete(Trainee trainee) {
    sessionFactory.getCurrentSession().remove(trainee);
    log.debug("Deleted trainee id={}", trainee.getId());
  }

  public List<Trainee> findAll() {
    return sessionFactory.getCurrentSession().createQuery("SELECT t FROM Trainee t", Trainee.class).list();
  }

}