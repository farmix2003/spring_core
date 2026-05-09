package farmix.com.spring_core.facade;

import farmix.com.spring_core.dao.TraineeDAO;
import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.Training;
import farmix.com.spring_core.service.TraineeService;
import farmix.com.spring_core.service.TrainerService;
import farmix.com.spring_core.service.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class GymFacade {

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Autowired
    public GymFacade(TraineeService traineeService, TrainerService trainerService, TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    public Trainee createTrainee(Trainee trainee) {
        return traineeService.save(trainee);
    }

    public Trainer createTrainer(Trainer trainer) {
        return trainerService.save(trainer);
    }

    public Training createTraining(Training training) {
        return trainingService.createTraining(training);
    }
}
