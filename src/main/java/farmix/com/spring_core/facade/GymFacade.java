package farmix.com.spring_core.facade;

import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.Training;
import farmix.com.spring_core.service.TraineeService;
import farmix.com.spring_core.service.TrainerService;
import farmix.com.spring_core.service.TrainingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Single entry-point for all Gym CRM operations.
 *
 * Rules:
 *  - createTrainer / createTrainee: open, no authentication required.
 *  - All other operations: authenticated inside the respective service method.
 *
 * Transactions are managed at the service layer — the facade itself is non-transactional
 * so each service call runs in its own transaction (appropriate granularity per use-case).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GymFacade {

    private final TrainerService trainerService;
    private final TraineeService traineeService;
    private final TrainingService trainingService;

    // ======================= TRAINER ================================== //

    /** 1. Create Trainer profile */
    public Trainer createTrainer(String firstName, String lastName, Long specializationId) {
        log.info("FACADE createTrainer: {} {}", firstName, lastName);
        return trainerService.createTrainer(firstName, lastName, specializationId);
    }

    /** 4. Trainer authentication */
    public boolean trainerLogin(String username, String password) {
        return trainerService.authenticate(username, password);
    }

    /** 5. Select Trainer profile by username */
    public Optional<Trainer> getTrainerProfile(String username, String password) {
        trainerService.authenticateOrThrow(username, password);
        return trainerService.findByUsername(username);
    }

    /** 8. Trainer password change */
    public void changeTrainerPassword(String username, String oldPassword, String newPassword) {
        trainerService.changePassword(username, oldPassword, newPassword);
    }

    /** 9. Update trainer profile */
    public Trainer updateTrainer(String username, String password,
                                 String newFirstName, String newLastName,
                                 Long newSpecializationId, Boolean isActive) {
        return trainerService.updateTrainer(
                username, password, newFirstName, newLastName, newSpecializationId, isActive);
    }

    /** 12. Activate / De-activate trainer */
    public void toggleTrainerActive(String username, String password) {
        trainerService.toggleActive(username, password);
    }

    /** 15. Get Trainer Trainings List */
    public List<Training> getTrainerTrainings(String username, String password,
                                              LocalDate fromDate, LocalDate toDate,
                                              String traineeName) {
        return trainingService.getTrainerTrainings(username, password, fromDate, toDate, traineeName);
    }

    // ======================= TRAINEE ================================== //

    /** 2. Create Trainee profile */
    public Trainee createTrainee(String firstName, String lastName,
                                 LocalDate dateOfBirth, String address) {
        log.info("FACADE createTrainee: {} {}", firstName, lastName);
        return traineeService.createTrainee(firstName, lastName, dateOfBirth, address);
    }

    /** 3. Trainee authentication */
    public boolean traineeLogin(String username, String password) {
        return traineeService.authenticate(username, password);
    }

    /** 6. Select Trainee profile by username */
    public Optional<Trainee> getTraineeProfile(String username, String password) {
        traineeService.authenticateOrThrow(username, password);
        return traineeService.findByUsername(username);
    }

    /** 7. Trainee password change */
    public void changeTraineePassword(String username, String oldPassword, String newPassword) {
        traineeService.changePassword(username, oldPassword, newPassword);
    }

    /** 10. Update trainee profile */
    public Trainee updateTrainee(String username, String password,
                                 String newFirstName, String newLastName,
                                 LocalDate newDateOfBirth, String newAddress, Boolean isActive) {
        return traineeService.updateTrainee(
                username, password, newFirstName, newLastName, newDateOfBirth, newAddress, isActive);
    }

    /** 11. Activate / De-activate trainee */
    public void toggleTraineeActive(String username, String password) {
        traineeService.toggleActive(username, password);
    }

    /** 13. Delete trainee profile (hard delete, cascades trainings) */
    public void deleteTrainee(String username, String password) {
        traineeService.deleteByUsername(username, password);
    }

    /** 14. Get Trainee Trainings List with criteria */
    public List<Training> getTraineeTrainings(String username, String password,
                                              LocalDate fromDate, LocalDate toDate,
                                              String trainerName, String trainingTypeName) {
        return trainingService.getTraineeTrainings(
                username, password, fromDate, toDate, trainerName, trainingTypeName);
    }

    /** 16. Add training */
    public Training addTraining(String traineeUsername, String traineePassword,
                                String trainerUsername, String trainingName,
                                Long trainingTypeId, LocalDate trainingDate, Integer duration) {
        return trainingService.addTraining(
                traineeUsername, traineePassword, trainerUsername,
                trainingName, trainingTypeId, trainingDate, duration);
    }

    /** 17. Get trainers not assigned to a trainee */
    public List<Trainer> getUnassignedTrainers(String traineeUsername, String traineePassword) {
        return traineeService.getUnassignedTrainers(traineeUsername, traineePassword);
    }

    /** 18. Update Trainee's trainers list */
    public Trainee updateTraineeTrainers(String username, String password, List<Long> trainerIds) {
        return traineeService.updateTrainersList(username, password, trainerIds);
    }
}