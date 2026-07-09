package farmix.com.spring_core.facade;

import farmix.com.spring_core.model.*;
import farmix.com.spring_core.service.TraineeService;
import farmix.com.spring_core.service.TrainerService;
import farmix.com.spring_core.service.TrainingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class GymFacade {

    private final TrainerService  trainerService;
    private final TraineeService  traineeService;
    private final TrainingService trainingService;

    // ======================= TRAINER ================================== //

    public TrainerService.TrainerCreationResult createTrainer(String firstName, String lastName, Long specializationId) {
        return trainerService.createTrainer(firstName, lastName, specializationId);
    }

    public boolean trainerLogin(String username, String password) {
        return trainerService.authenticate(username, password);
    }

    public Optional<Trainer> getTrainerProfile(String username, String password) {
        trainerService.authenticateOrThrow(username, password);
        return trainerService.findByUsername(username);
    }

    public Optional<Trainer> getTrainerProfile(String username) {
        return trainerService.findByUsername(username);
    }

    public void changeTrainerPassword(String username, String oldPassword, String newPassword) {
        trainerService.changePassword(username, oldPassword, newPassword);
    }

    public Trainer updateTrainer(String username, String password,
                                 String newFirstName, String newLastName,
                                 Long newSpecializationId, Boolean isActive) {
        return trainerService.updateTrainer(username, password, newFirstName, newLastName, newSpecializationId, isActive);
    }

    public void toggleTrainerActive(String username, String password) {
        trainerService.toggleActive(username, password);
    }

    public List<Training> getTrainerTrainings(String username, String password,
                                              LocalDate fromDate, LocalDate toDate,
                                              String traineeName) {
        return trainingService.getTrainerTrainings(username, password, fromDate, toDate, traineeName);
    }

    public List<Training> getTrainerTrainings(String username, LocalDate fromDate, LocalDate toDate,
                                              String traineeName) {
        return trainingService.getTrainerTrainings(username, fromDate, toDate, traineeName);
    }

    // ======================= TRAINEE ================================== //

    public TraineeService.TraineeCreationResult createTrainee(String firstName, String lastName,
                                                              LocalDate dateOfBirth, String address) {
        return traineeService.createTrainee(firstName, lastName, dateOfBirth, address);
    }

    public boolean traineeLogin(String username, String password) {
        return traineeService.authenticate(username, password);
    }

    public Optional<Trainee> getTraineeProfile(String username, String password) {
        traineeService.authenticateOrThrow(username, password);
        return traineeService.findByUsername(username);
    }

    public Optional<Trainee> getTraineeProfile(String username) {
        return traineeService.findByUsername(username);
    }

    public void changeTraineePassword(String username, String oldPassword, String newPassword) {
        traineeService.changePassword(username, oldPassword, newPassword);
    }

    public Trainee updateTrainee(String username, String password,
                                 String newFirstName, String newLastName,
                                 LocalDate newDateOfBirth, String newAddress, Boolean isActive) {
        return traineeService.updateTrainee(username, password, newFirstName, newLastName,
                newDateOfBirth, newAddress, isActive);
    }

    public void toggleTraineeActive(String username, String password) {
        traineeService.toggleActive(username, password);
    }

    public void deleteTrainee(String username, String password) {
        traineeService.deleteByUsername(username, password);
    }

    public List<Training> getTraineeTrainings(String username, String password,
                                              LocalDate fromDate, LocalDate toDate,
                                              String trainerName, String trainingTypeName) {
        return trainingService.getTraineeTrainings(username, password, fromDate, toDate, trainerName, trainingTypeName);
    }

    public List<Training> getTraineeTrainings(String username, LocalDate fromDate, LocalDate toDate,
                                              String trainerName, String trainingTypeName) {
        return trainingService.getTraineeTrainings(username, fromDate, toDate, trainerName, trainingTypeName);
    }

    public Training addTraining(String traineeUsername, String traineePassword,
                                String trainerUsername, String trainingName,
                                Long trainingTypeId, LocalDate trainingDate, Integer duration) {
        return trainingService.addTraining(traineeUsername, traineePassword, trainerUsername,
                trainingName, trainingTypeId, trainingDate, duration);
    }

    public void deleteTraining(Long trainingId) {
        trainingService.deleteTraining(trainingId);
    }

    public List<Trainer> getUnassignedTrainers(String traineeUsername, String traineePassword) {
        return traineeService.getUnassignedTrainers(traineeUsername, traineePassword);
    }

    public List<Trainer> getUnassignedTrainers(String traineeUsername) {
        return traineeService.getUnassignedTrainers(traineeUsername);
    }

    public Trainee updateTraineeTrainers(String username, String password, List<Long> trainerIds) {
        return traineeService.updateTrainersList(username, password, trainerIds);
    }
}
