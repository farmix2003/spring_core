package farmix.com.spring_core.service;

import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.Trainer;

import java.util.List;

public interface TrainerService {
    Trainer findById(Long id);
    List<Trainer> findAll();
    Trainer save(Trainer trainee);
    Trainer update(Trainer trainee);
    void delete(Long id);
}
