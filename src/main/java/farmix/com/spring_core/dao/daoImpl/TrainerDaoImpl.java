package farmix.com.spring_core.dao.daoImpl;

import farmix.com.spring_core.dao.TrainerDAO;
import farmix.com.spring_core.model.Trainer;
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
public class TrainerDaoImpl implements TrainerDAO {

    private static final Logger logger = LoggerFactory.getLogger(TrainerDaoImpl.class);
    private Map<Long, Trainer> storage;

    @Autowired
    public void setStorage(Storage traineeStorage) {
        this.storage = traineeStorage.getTrainers();
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        return storage.values()
                .stream()
                .filter(trainee -> trainee.getUsername().equals(username))
                .findFirst();
    }

    @Override
    public Trainer save(Trainer trainer) {
        return storage.put(trainer.getId(), trainer);
    }

    @Override
    public Optional<Trainer> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Trainer> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Trainer update(Trainer trainer) {
        return storage.put(trainer.getId(), trainer);
    }

    @Override
    public void deleteById(Long id) {
       storage.remove(id);
    }
}
