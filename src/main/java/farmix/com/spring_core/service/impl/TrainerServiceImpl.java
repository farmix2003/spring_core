package farmix.com.spring_core.service.impl;

import farmix.com.spring_core.dao.TrainerDAO;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.service.TrainerService;
import farmix.com.spring_core.utils.PasswordGenerator;
import farmix.com.spring_core.utils.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class TrainerServiceImpl implements TrainerService {

    private static final Logger log =
            LoggerFactory.getLogger(TrainerServiceImpl.class);

    private TrainerDAO trainerDAO;
    private PasswordGenerator passwordGenerator;
    private UsernameGenerator usernameGenerator;

    @Autowired
    public void setTrainerDAO(TrainerDAO trainerDAO) {
        this.trainerDAO = trainerDAO;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator) {
        this.passwordGenerator = passwordGenerator;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator) {
        this.usernameGenerator = usernameGenerator;
    }


    @Override
    public Trainer findById(Long id) {
        return trainerDAO.findById(id).orElse(null);
    }

    @Override
    public List<Trainer> findAll() {
        return trainerDAO.findAll();
    }

    @Override
    public Trainer save(Trainer trainer) {
        Set<String> usernames = trainerDAO.findAll()
                .stream()
                .map(Trainer::getUsername)
                .collect(java.util.stream.Collectors.toSet());
        trainer.setUsername(
                usernameGenerator.generateUsername(
                        trainer.getFirstName(),
                        trainer.getLastName(),
                        usernames
                )        );
        trainer.setPassword(passwordGenerator.generatePassword());
        trainer.setId(trainer.getId());
        log.info("Trainer saved for username {}", trainer.getUsername());
        return trainerDAO.save(trainer);
    }

    @Override
    public Trainer update(Trainer trainer) {
        log.info("Trainer updated for username {}", trainer.getUsername());
        return trainerDAO.update(trainer);
    }

    @Override
    public void delete(Long id) {
       trainerDAO.deleteById(id);
       log.info("Trainer deleted for username {}", id);
    }
}
