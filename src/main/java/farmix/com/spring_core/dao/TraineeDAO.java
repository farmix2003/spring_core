package farmix.com.spring_core.dao;

import farmix.com.spring_core.model.Trainee;

import java.util.Optional;

public interface TraineeDAO extends GenericDAO<Trainee> {

  Optional<Trainee> findByUsername(String username);

}
