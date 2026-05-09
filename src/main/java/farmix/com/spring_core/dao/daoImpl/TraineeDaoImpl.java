package farmix.com.spring_core.dao.daoImpl;

import farmix.com.spring_core.dao.TraineeDAO;
import farmix.com.spring_core.model.Trainee;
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
public class TraineeDaoImpl implements TraineeDAO {

    private static final Logger logger = LoggerFactory.getLogger(TraineeDaoImpl.class);
    private Map<Long, Trainee> storage;
    @Autowired
    public void setStorage(Storage traineeStorage) {
      this.storage = traineeStorage.getTrainees();
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        return storage.values().stream()
                .filter(trainee -> trainee.getUsername().equals(username))
                .findFirst();
    }

    @Override
    public Trainee save(Trainee trainee) {
       storage.put(trainee.getId(), trainee);
       logger.info("Trainee save success with id: {}", trainee.getId());
       return trainee;
    }

    @Override
    public Optional<Trainee> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Trainee> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Trainee update(Trainee trainee) {
        storage.put(trainee.getId(), trainee);
        logger.info("Trainee update success with id: {}", trainee.getId());
        return trainee;
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
        logger.info("Trainee delete success with id: {}", id);
    }
}
