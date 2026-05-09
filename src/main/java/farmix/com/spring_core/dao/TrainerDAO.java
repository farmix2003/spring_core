package farmix.com.spring_core.dao;

import farmix.com.spring_core.model.Trainer;

import java.util.Optional;

public interface TrainerDAO extends GenericDAO<Trainer> {
    Optional<Trainer> findByUsername(String username);
}
