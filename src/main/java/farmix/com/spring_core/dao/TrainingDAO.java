package farmix.com.spring_core.dao;

import farmix.com.spring_core.model.Training;

import java.util.List;
import java.util.Optional;

public interface TrainingDAO extends GenericDAO<Training> {
    List<Training> findByTraineeId(Long traineeId);
    Optional<Training> findById(Long id);
}
