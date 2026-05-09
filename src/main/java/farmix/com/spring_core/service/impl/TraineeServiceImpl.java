package farmix.com.spring_core.service.impl;

import farmix.com.spring_core.dao.TraineeDAO;
import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.User;
import farmix.com.spring_core.service.TraineeService;
import farmix.com.spring_core.utils.PasswordGenerator;
import farmix.com.spring_core.utils.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TraineeServiceImpl implements TraineeService {
    private static final Logger log =
            LoggerFactory.getLogger(TraineeServiceImpl.class);

    private TraineeDAO traineeDAO;
    private PasswordGenerator passwordGenerator;
    private UsernameGenerator usernameGenerator;

    @Autowired
    public void setTraineeDAO(TraineeDAO traineeDAO) {
        this.traineeDAO = traineeDAO;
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
    public Trainee save(Trainee trainee) {
        Set<String> usernames = traineeDAO.findAll()
                .stream()
                .map(User::getUsername)
                .collect(Collectors.toSet());
        trainee.setUsername(
                usernameGenerator.generateUsername(
                        trainee.getFirstName(),
                        trainee.getLastName(),
                        usernames
                )
        );
        trainee.setPassword(passwordGenerator.generatePassword());
        trainee.setId(trainee.getId());
        log.info("Trainee saved for username {}", trainee.getUsername());
        return traineeDAO.save(trainee);
    }

    @Override
    public Trainee update(Trainee trainee) {
        log.info("Trainee updated for username {}", trainee.getId());
        return traineeDAO.update(trainee);
    }

    @Override
    public void delete(Long id) {
        log.info("Trainee deleted for username {}", id);
        traineeDAO.deleteById(id);
    }

    @Override
    public Optional<Trainee> findById(Long id) {
        return traineeDAO.findById(id);
    }

    @Override
    public List<Trainee> findAll() {
        return new ArrayList<>(traineeDAO.findAll());
    }
}
