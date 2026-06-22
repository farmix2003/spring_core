package farmix.com.spring_core.service;
import farmix.com.spring_core.dao.TrainerDAO;
import farmix.com.spring_core.dao.TrainingTypeDAO;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.TrainingType;
import farmix.com.spring_core.model.User;
import farmix.com.spring_core.utils.PasswordGenerator;
import farmix.com.spring_core.utils.UsernameGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    @Mock private TrainerDAO trainerRepository;
    @Mock private TrainingTypeDAO trainingTypeRepository;
    @Mock private UsernameGenerator usernameGenerator;
    @Mock private PasswordGenerator passwordGenerator;

    @InjectMocks private TrainerService trainerService;

    private User user;
    private Trainer trainer;
    private TrainingType specialization;

    @BeforeEach
    void setUp() {
        specialization = TrainingType.builder().id(1L).trainingTypeName("Yoga").build();

        user = User.builder()
                .id(1L).firstName("John").lastName("Doe")
                .username("John.Doe").password("secret1234").isActive(true).build();

        trainer = Trainer.builder().id(1L).user(user).specialization(specialization).build();
    }

    // ------------------------------------------------------------------ //
    //  createTrainer
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("createTrainer: generates credentials and saves trainer")
    void createTrainer_success() {
        when(usernameGenerator.generateUniqueUsername("John", "Doe")).thenReturn("John.Doe");
        when(passwordGenerator.generatePassword()).thenReturn("abc1234567");
        when(trainingTypeRepository.findById(1L)).thenReturn(Optional.of(specialization));
        when(trainerRepository.save(any(Trainer.class))).thenReturn(trainer);

        TrainerService.TrainerCreationResult result = trainerService.createTrainer("John", "Doe", 1L);

        assertThat(result).isNotNull();
        assertThat(result.trainer()).isNotNull();
        assertThat(result.rawPassword()).isNotNull();
        verify(trainerRepository).save(any(Trainer.class));
    }

    @Test
    @DisplayName("createTrainer: null specializationId is allowed (no specialization)")
    void createTrainer_noSpecialization() {
        when(usernameGenerator.generateUniqueUsername("John", "Doe")).thenReturn("John.Doe");
        when(passwordGenerator.generatePassword()).thenReturn("abc1234567");
        when(trainerRepository.save(any(Trainer.class))).thenReturn(trainer);

        assertThatCode(() -> trainerService.createTrainer("John", "Doe", null))
                .doesNotThrowAnyException();
        verifyNoInteractions(trainingTypeRepository);
    }

    @Test
    @DisplayName("createTrainer: blank first name throws IllegalArgumentException")
    void createTrainer_blankFirstName_throws() {
        assertThatThrownBy(() -> trainerService.createTrainer("", "Doe", 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("First name");
    }

    @Test
    @DisplayName("createTrainer: unknown specialization throws")
    void createTrainer_unknownSpecialization_throws() {
        when(trainingTypeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainerService.createTrainer("Jane", "Doe", 99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("TrainingType not found");
    }

    // ------------------------------------------------------------------ //
    //  authenticate
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("authenticate: correct credentials returns true")
    void authenticate_correct_returnsTrue() {
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));

        assertThat(trainerService.authenticate("John.Doe", "secret1234")).isTrue();
    }

    @Test
    @DisplayName("authenticate: wrong password returns false")
    void authenticate_wrongPassword_returnsFalse() {
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));

        assertThat(trainerService.authenticate("John.Doe", "wrong")).isFalse();
    }

    @Test
    @DisplayName("authenticate: unknown username returns false")
    void authenticate_unknownUsername_returnsFalse() {
        when(trainerRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThat(trainerService.authenticate("ghost", "any")).isFalse();
    }

    // ------------------------------------------------------------------ //
    //  findByUsername
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("findByUsername: existing username returns trainer")
    void findByUsername_found() {
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));

        Optional<Trainer> result = trainerService.findByUsername("John.Doe");

        assertThat(result).isPresent();
        assertThat(result.get().getUser().getUsername()).isEqualTo("John.Doe");
    }

    @Test
    @DisplayName("findByUsername: non-existing username returns empty")
    void findByUsername_notFound() {
        when(trainerRepository.findByUsername("nobody")).thenReturn(Optional.empty());

        assertThat(trainerService.findByUsername("nobody")).isEmpty();
    }

    // ------------------------------------------------------------------ //
    //  changePassword
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("changePassword: valid old password updates to new password")
    void changePassword_success() {
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));

        trainerService.changePassword("John.Doe", "secret1234", "newPass999");

        assertThat(trainer.getUser().getPassword()).isEqualTo("newPass999");
    }

    @Test
    @DisplayName("changePassword: wrong old password throws SecurityException")
    void changePassword_wrongOld_throws() {
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));

        assertThatThrownBy(() -> trainerService.changePassword("John.Doe", "badOld", "newPass"))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    @DisplayName("changePassword: blank new password throws IllegalArgumentException")
    void changePassword_blankNew_throws() {
        assertThatThrownBy(() -> trainerService.changePassword("John.Doe", "secret1234", ""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("New password");
    }

    // ------------------------------------------------------------------ //
    //  toggleActive
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("toggleActive: flips isActive from true to false")
    void toggleActive_trueToFalse() {
        user.setIsActive(true);
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));

        trainerService.toggleActive("John.Doe", "secret1234");

        assertThat(trainer.getUser().getIsActive()).isFalse();
    }

    @Test
    @DisplayName("toggleActive: NOT idempotent — calling twice restores original state")
    void toggleActive_notIdempotent() {
        user.setIsActive(true);
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));

        trainerService.toggleActive("John.Doe", "secret1234"); // true → false
        trainerService.toggleActive("John.Doe", "secret1234"); // false → true

        assertThat(trainer.getUser().getIsActive()).isTrue();
    }

    // ------------------------------------------------------------------ //
    //  updateTrainer
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("updateTrainer: updates first and last name")
    void updateTrainer_updatesName() {
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));

        Trainer updated = trainerService.updateTrainer(
                "John.Doe", "secret1234", "Johnny", "Smith", null, null);

        assertThat(updated.getUser().getFirstName()).isEqualTo("Johnny");
        assertThat(updated.getUser().getLastName()).isEqualTo("Smith");
    }

    @Test
    @DisplayName("updateTrainer: updates specialization")
    void updateTrainer_updatesSpecialization() {
        TrainingType newSpec = TrainingType.builder().id(2L).trainingTypeName("Cardio").build();
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));
        when(trainingTypeRepository.findById(2L)).thenReturn(Optional.of(newSpec));

        Trainer updated = trainerService.updateTrainer(
                "John.Doe", "secret1234", null, null, 2L, null);

        assertThat(updated.getSpecialization().getTrainingTypeName()).isEqualTo("Cardio");
    }

    @Test
    @DisplayName("updateTrainer: wrong password throws SecurityException")
    void updateTrainer_wrongPassword_throws() {
        when(trainerRepository.findByUsername("John.Doe")).thenReturn(Optional.of(trainer));

        assertThatThrownBy(() ->
                trainerService.updateTrainer("John.Doe", "wrong", "New", "Name", null, null))
                .isInstanceOf(SecurityException.class);
    }
}