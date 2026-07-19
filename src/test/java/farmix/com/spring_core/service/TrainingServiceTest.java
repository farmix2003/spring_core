package farmix.com.spring_core.service;
import farmix.com.spring_core.dao.TraineeDAO;
import farmix.com.spring_core.dao.TrainerDAO;
import farmix.com.spring_core.dao.TrainingDAO;
import farmix.com.spring_core.dao.TrainingTypeDAO;
import farmix.com.spring_core.integration.workload.TrainerWorkloadEvent;
import farmix.com.spring_core.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock private TrainingDAO trainingRepository;
    @Mock private TraineeDAO traineeRepository;
    @Mock private TrainerDAO trainerRepository;
    @Mock private TrainingTypeDAO trainingTypeRepository;
    @Mock private TraineeService traineeService;
    @Mock private TrainerService trainerService;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks private TrainingService trainingService;

    private User traineeUser;
    private User trainerUser;
    private Trainee trainee;
    private Trainer trainer;
    private TrainingType trainingType;
    private Training training;

    @BeforeEach
    void setUp() {
         traineeUser = User.builder().id(1L).firstName("Alice").lastName("Smith")
                .username("Alice.Smith").password("pass123456").isActive(true).build();
         trainerUser = User.builder().id(2L).firstName("John").lastName("Doe")
                .username("John.Doe").password("secret1234").isActive(true).build();

        trainingType = TrainingType.builder().id(1L).trainingTypeName("Yoga").build();
        trainee = Trainee.builder().user(traineeUser).build();
        trainer = Trainer.builder().id(1L).user(trainerUser).build();

        training = Training.builder()
                .id(1L).trainee(trainee).trainer(trainer)
                .trainingName("Morning Yoga").trainingType(trainingType)
                .trainingDate(LocalDate.of(2024, 3, 15)).trainingDuration(60).build();
    }

    // ------------------------------------------------------------------ //
    //  addTraining
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("addTraining: saves training when all inputs are valid")
    void addTraining_success() {
        when(traineeService.authenticate("Alice.Smith", "pass123456")).thenReturn(true);
        when(traineeRepository.findByUsername("Alice.Smith")).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));
        when(trainingTypeRepository.findById(1L)).thenReturn(Optional.of(trainingType));
        when(trainingRepository.save(any(Training.class))).thenReturn(training);

        Training result = trainingService.addTraining(
                "Alice.Smith", "pass123456", "John.Doe",
                "Morning Yoga", 1L, LocalDate.of(2024, 3, 15), 60);

        assertThat(result).isNotNull();
        assertThat(result.getTrainingName()).isEqualTo("Morning Yoga");
        verify(trainingRepository).save(any(Training.class));
        verify(eventPublisher).publishEvent(any(TrainerWorkloadEvent.class));
    }

    @Test
    @DisplayName("addTraining: bad trainee credentials throw SecurityException")
    void addTraining_badCredentials_throws() {
        when(traineeService.authenticate("Alice.Smith", "wrong")).thenReturn(false);

        assertThatThrownBy(() -> trainingService.addTraining(
                "Alice.Smith", "wrong", "John.Doe",
                "Yoga", 1L, LocalDate.now(), 60))
                .isInstanceOf(SecurityException.class);

        verify(trainingRepository, never()).save(any());
    }


    @Test
    @DisplayName("addTraining: blank training name throws IllegalArgumentException")
    void addTraining_blankName_throws() {
        when(traineeService.authenticate("Alice.Smith", "pass123456")).thenReturn(true);

        assertThatThrownBy(() -> trainingService.addTraining(
                "Alice.Smith", "pass123456", "John.Doe",
                "", 1L, LocalDate.now(), 60))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Training name");
    }

    @Test
    @DisplayName("addTraining: zero duration throws IllegalArgumentException")
    void addTraining_zeroDuration_throws() {
        when(traineeService.authenticate("Alice.Smith", "pass123456")).thenReturn(true);

        assertThatThrownBy(() -> trainingService.addTraining(
                "Alice.Smith", "pass123456", "John.Doe",
                "Yoga", 1L, LocalDate.now(), 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("duration");
    }

    @Test
    @DisplayName("addTraining: unknown trainer throws IllegalArgumentException")
    void addTraining_unknownTrainer_throws() {
        when(traineeService.authenticate("Alice.Smith", "pass123456")).thenReturn(true);
        when(traineeRepository.findByUsername("Alice.Smith")).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingService.addTraining(
                "Alice.Smith", "pass123456", "ghost",
                "Yoga", 1L, LocalDate.now(), 60))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Trainer not found");
    }

    @Test
    @DisplayName("addTraining: unknown training type throws IllegalArgumentException")
    void addTraining_unknownType_throws() {
        when(traineeService.authenticate("Alice.Smith", "pass123456")).thenReturn(true);
        when(traineeRepository.findByUsername("Alice.Smith")).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));
        when(trainingTypeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingService.addTraining(
                "Alice.Smith", "pass123456", "John.Doe",
                "Yoga", 99L, LocalDate.now(), 60))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("TrainingType not found");
    }

    // ------------------------------------------------------------------ //
    //  getTraineeTrainings
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("getTraineeTrainings: returns filtered list for authenticated trainee")
    void getTraineeTrainings_success() {
        when(traineeService.authenticate("Alice.Smith", "pass123456")).thenReturn(true);
        when(trainingRepository.findTraineeTrainings(
                eq("Alice.Smith"), isNull(), isNull(), isNull(), isNull()))
                .thenReturn(List.of(training));

        List<Training> result = trainingService.getTraineeTrainings(
                "Alice.Smith", "pass123456", null, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTrainingName()).isEqualTo("Morning Yoga");
    }

    @Test
    @DisplayName("getTraineeTrainings: bad credentials throw SecurityException")
    void getTraineeTrainings_badCredentials_throws() {
        when(traineeService.authenticate("Alice.Smith", "wrong")).thenReturn(false);

        assertThatThrownBy(() -> trainingService.getTraineeTrainings(
                "Alice.Smith", "wrong", null, null, null, null))
                .isInstanceOf(SecurityException.class);
    }

    // ------------------------------------------------------------------ //
    //  getTrainerTrainings
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("getTrainerTrainings: returns filtered list for authenticated trainer")
    void getTrainerTrainings_success() {
        when(trainerService.authenticate("John.Doe", "secret1234")).thenReturn(true);
        when(trainingRepository.findTrainerTrainings(
                eq("John.Doe"), isNull(), isNull(), isNull()))
                .thenReturn(List.of(training));

        List<Training> result = trainingService.getTrainerTrainings(
                "John.Doe", "secret1234", null, null, null);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("getTrainerTrainings: bad credentials throw SecurityException")
    void getTrainerTrainings_badCredentials_throws() {
        when(trainerService.authenticate("John.Doe", "wrong")).thenReturn(false);

        assertThatThrownBy(() -> trainingService.getTrainerTrainings(
                "John.Doe", "wrong", null, null, null))
                .isInstanceOf(SecurityException.class);
    }
}
