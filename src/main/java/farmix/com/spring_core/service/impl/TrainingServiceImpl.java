package farmix.com.spring_core.service.impl;

import farmix.com.spring_core.dao.TraineeDAO;
import farmix.com.spring_core.dao.TrainingDAO;
import farmix.com.spring_core.dao.daoImpl.TrainingDaoImpl;
import farmix.com.spring_core.model.Training;
import farmix.com.spring_core.service.TrainingService;
import farmix.com.spring_core.utils.PasswordGenerator;
import farmix.com.spring_core.utils.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TrainingServiceImpl implements TrainingService {

    private static final Logger log =
            LoggerFactory.getLogger(TrainingServiceImpl.class);

    private TrainingDAO trainingDAO;
    private PasswordGenerator passwordGenerator;
    private UsernameGenerator usernameGenerator;

    @Autowired
    public void setTraineeDAO(TrainingDAO trainingDAO) {
        this.trainingDAO = trainingDAO;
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
    public Training createTraining(Training training) {
        log.info("Creating training: {}", training);
        return trainingDAO.save(training);
    }

    @Override
    public Training getTrainingById(Long id) {
        return trainingDAO.findById(id).orElse(null);
    }

    @Override
    public void deleteTrainingById(Long id) {
        trainingDAO.deleteById(id) ;
        log.info("Deleting training: {}", id);
    }
}
