package farmix.com.spring_core.dao.daoImpl;

import farmix.com.spring_core.dao.TrainingDAO;
import farmix.com.spring_core.model.Training;
import farmix.com.spring_core.storage.Storage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class TrainingDaoImpl implements TrainingDAO {

    private static final Logger logger = LoggerFactory.getLogger(TrainingDaoImpl.class);
    private Map<Long, Training> storage;
    @Autowired
    public void setStorage(Storage traineeStorage) {
        this.storage = traineeStorage.getTrainings();
    }


    @Override
    public List<Training> findByTraineeId(Long traineeId) {
        return storage.values().stream()
                .filter(training -> training.getTraineeId().equals(traineeId))
                .toList();
    }

    @Override
    public Training save(Training training) {
        return storage.put(training.getId(), training);
    }

    @Override
    public Optional<Training> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Training> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Training update(Training training) {
        return storage.put(training.getId(), training);
    }

    @Override
    public void deleteById(Long id) {
      storage.remove(id);
    }
}
