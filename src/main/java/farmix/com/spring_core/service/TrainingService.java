package farmix.com.spring_core.service;

import farmix.com.spring_core.dao.TraineeDAO;
import farmix.com.spring_core.dao.TrainerDAO;
import farmix.com.spring_core.dao.TrainingDAO;
import farmix.com.spring_core.dao.TrainingTypeDAO;
import farmix.com.spring_core.exception.ResourceNotFoundException;
import farmix.com.spring_core.integration.workload.TrainerWorkloadAction;
import farmix.com.spring_core.integration.workload.TrainerWorkloadEvent;
import farmix.com.spring_core.integration.workload.TrainerWorkloadRequest;
import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.Training;
import farmix.com.spring_core.model.TrainingType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingService {

    private final TrainingDAO trainingRepository;
    private final TraineeDAO traineeRepository;
    private final TrainerDAO trainerRepository;
    private final TrainingTypeDAO trainingTypeRepository;
    private final TraineeService         traineeService;
    private final TrainerService         trainerService;
    private final ApplicationEventPublisher eventPublisher;

    // ------------------------------------------------------------------ //
    //  14. Get Trainee Trainings List with optional criteria
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public List<Training> getTraineeTrainings(String username, String password,
                                              LocalDate fromDate, LocalDate toDate,
                                              String trainerName, String trainingTypeName) {
        log.debug("Fetching trainings for trainee: username={}", username);
        if (!traineeService.authenticate(username, password)) {
            throw new SecurityException("Invalid credentials for trainee: " + username);
        }
        return trainingRepository.findTraineeTrainings(
                username, fromDate, toDate, trainerName, trainingTypeName);
    }

    @Transactional(readOnly = true)
    public List<Training> getTraineeTrainings(String username,
                                              LocalDate fromDate, LocalDate toDate,
                                              String trainerName, String trainingTypeName) {
        log.debug("Fetching trainings for authenticated trainee: username={}", username);
        return trainingRepository.findTraineeTrainings(
                username, fromDate, toDate, trainerName, trainingTypeName);
    }

    // ------------------------------------------------------------------ //
    //  15. Get Trainer Trainings List with optional criteria
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public List<Training> getTrainerTrainings(String username, String password,
                                              LocalDate fromDate, LocalDate toDate,
                                              String traineeName) {
        log.debug("Fetching trainings for trainer: username={}", username);
        if (!trainerService.authenticate(username, password)) {
            throw new SecurityException("Invalid credentials for trainer: " + username);
        }
        return trainingRepository.findTrainerTrainings(username, fromDate, toDate, traineeName);
    }

    @Transactional(readOnly = true)
    public List<Training> getTrainerTrainings(String username, LocalDate fromDate, LocalDate toDate,
                                              String traineeName) {
        log.debug("Fetching trainings for authenticated trainer: username={}", username);
        return trainingRepository.findTrainerTrainings(username, fromDate, toDate, traineeName);
    }

    // ------------------------------------------------------------------ //
    //  16. Add training
    //  Transaction: reads trainee + trainer + type, then writes Training row
    // ------------------------------------------------------------------ //
    @Transactional
    public Training addTraining(String traineeUsername, String traineePassword,
                                String trainerUsername,
                                String trainingName, Long trainingTypeId,
                                LocalDate trainingDate, Integer durationMinutes) {
        log.info("Adding training: trainee={}, trainer={}", traineeUsername, trainerUsername);

        if (!traineeService.authenticate(traineeUsername, traineePassword)) {
            throw new SecurityException("Invalid credentials for trainee: " + traineeUsername);
        }

        validateNotBlank(trainingName, "Training name");
        if (trainingDate    == null) throw new IllegalArgumentException("Training date is required");
        if (durationMinutes == null || durationMinutes <= 0)
            throw new IllegalArgumentException("Training duration must be a positive number");

        Trainee trainee = traineeRepository.findByUsername(traineeUsername)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Trainee not found: " + traineeUsername));
        Trainer trainer = trainerRepository.findByUsername(trainerUsername)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Trainer not found: " + trainerUsername));
        TrainingType type = trainingTypeRepository.findById(trainingTypeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "TrainingType not found: " + trainingTypeId));

        Training training = Training.builder()
                .trainee(trainee)
                .trainer(trainer)
                .trainingName(trainingName)
                .trainingType(type)
                .trainingDate(trainingDate)
                .trainingDuration(durationMinutes)
                .build();

        Training saved = trainingRepository.save(training);
        log.info("Training added: id={}", saved.getId());
        publishTrainerWorkload(saved, TrainerWorkloadAction.ADD);
        return saved;
    }

    @Transactional
    public void deleteTraining(Long trainingId) {
        if (trainingId == null) {
            throw new IllegalArgumentException("Training id is required");
        }

        Training training = trainingRepository.findById(trainingId)
                .orElseThrow(() -> new ResourceNotFoundException("Training not found: " + trainingId));

        publishTrainerWorkload(training, TrainerWorkloadAction.DELETE);
        trainingRepository.delete(training);
        log.info("Training deleted: id={}", trainingId);
    }

    private void publishTrainerWorkload(Training training, TrainerWorkloadAction action) {
        Trainer trainer = training.getTrainer();
        TrainerWorkloadRequest request = new TrainerWorkloadRequest(
                trainer.getUser().getUsername(),
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                trainer.getUser().getIsActive(),
                training.getTrainingDate(),
                training.getTrainingDuration(),
                action
        );
        eventPublisher.publishEvent(new TrainerWorkloadEvent(request));
    }

    private void validateNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}
