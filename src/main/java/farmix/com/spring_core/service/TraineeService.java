package farmix.com.spring_core.service;

import farmix.com.spring_core.model.Trainee;

import java.util.List;
import java.util.Optional;

public interface TraineeService {

    Trainee save(Trainee trainee);
    Trainee update(Trainee trainee);
    void delete(Long id);
    Optional<Trainee> findById(Long id);
    List<Trainee> findAll();

}
