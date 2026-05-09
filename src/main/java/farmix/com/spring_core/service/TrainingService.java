package farmix.com.spring_core.service;

import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.Training;

public interface TrainingService {
    Training createTraining(Training training);
    Training getTrainingById(Long id);
    void deleteTrainingById(Long id);
}
