package farmix.com.spring_core.service;

import farmix.com.spring_core.dao.TraineeDAO;
import farmix.com.spring_core.dao.TrainerDAO;
import farmix.com.spring_core.dao.UserDAO;
import farmix.com.spring_core.model.Trainee;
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

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TraineeServiceTest {

    @Mock private TraineeDAO traineeRepository;
    @Mock private TrainerDAO trainerRepository;
    @Mock private UserDAO userRepository;
    @Mock private UsernameGenerator  usernameGenerator;
    @Mock private PasswordGenerator passwordGenerator;

    @InjectMocks private TraineeService traineeService;

    private User user;
    private Trainee trainee;

    @BeforeEach
    public void setUp() {
        user = User.builder()
                .id(1L)
                .firstName("Mason")
                .lastName("Smith")
                .username("Alice.Smith")
                .password("pass1234")
                .isActive(true)
                .build();

        trainee = Trainee.builder()
                .id(1L)
                .dateOfBirth(LocalDate.of(1990, 1, 11))
                .address("123 Main St")
                .user(user)
                .build();
    }

    @Test
    @DisplayName("Test creating a new trainee")
    public void createTrainee() {
        when(usernameGenerator.generateUniqueUsername("Mason", "Smith")).thenReturn("Mason.Smith");
        when(passwordGenerator.generatePassword()).thenReturn("pass1234");
        when(traineeRepository.save(any(Trainee.class))).thenReturn(trainee);

        Trainee res = traineeService.createTrainee("Mason", "Smith", LocalDate.of(1990, 1, 11), "123 Main St").trainee();

        assertThat(res).isNotNull();
        verify(traineeRepository).save(any(Trainee.class));
    }

    @Test
    @DisplayName("CreateTrainee: Last name is blank")
    public void createTrainee_blankLastName() {
        assertThatThrownBy(() -> traineeService.createTrainee("Mason", " ", LocalDate.of(1990, 1, 11), "123 Main St"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Last name must not be blank");
    }

    @Test
    @DisplayName("createTrainee: optional fields (dateOfBirth, address) may be null")
    public void createTrainee_optionalFields_null() {
        when(usernameGenerator.generateUniqueUsername("Mason", "Smith")).thenReturn("Mason.Smith");
        when(passwordGenerator.generatePassword()).thenReturn("pass1234");
        when(traineeRepository.save(any(Trainee.class))).thenReturn(trainee);
        assertThatCode(() -> traineeService.createTrainee("Mason", "Smith", null, null))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Test authenticating a trainee with correct credentials")
    public void authenticate_success() {
        when(traineeRepository.findByUsername("Mason.Smith")).thenReturn(java.util.Optional.of(trainee));

        assertThat(traineeService.authenticate("Mason.Smith", "pass1234")).isTrue();
    }

    @Test
    @DisplayName("Test authenticating a trainee with incorrect credentials")
    public void authenticate_failure() {
        when(traineeRepository.findByUsername("Mason.Smith")).thenReturn(java.util.Optional.of(trainee));

        assertThat(traineeService.authenticate("Mason.Smith", "wrongpassword")).isFalse();
    }

    @Test
    @DisplayName("Test getting a trainee by ID")
    public void getTraineeById() {
        when(traineeRepository.findByUsername("Mason.Smith")).thenReturn(java.util.Optional.of(trainee));

        Optional<Trainee> result = traineeService.findByUsername("Mason.Smith");
        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("changePassword: valid credentials update")
    void changePassword() {
        when(traineeRepository.findByUsername("Mason.Smith")).thenReturn(Optional.of(trainee));

        traineeService.changePassword("Mason.Smith", "pass1234", "newPass");

        // Dirty checking handles the UPDATE — verify the mutation happened instead
        assertThat(trainee.getUser().getPassword()).isEqualTo("newPass");
    }

    @Test
    @DisplayName("changePassword: invalid old password")
    public void changePassword_invalidOldPassword() {
        when(traineeRepository.findByUsername("Mason.Smith")).thenReturn(java.util.Optional.of(trainee));

        assertThatThrownBy(() -> traineeService.changePassword("Mason.Smith", "wrongoldpass", "newpass5678"))
                .isInstanceOf(SecurityException.class);;
    }

    @Test
    @DisplayName("changePassword: blank new) password")
    public void changePassword_blankNew() {
        assertThatThrownBy(() -> traineeService.changePassword("Mason.Smith", "pass1234", ""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("New password must not be blank");
    }

    @Test
    @DisplayName("toggleActive: isActive flips from true to false")
    public void toggleActive_isActive_flips_from_true_to_false() {
        user.setIsActive(true);
        when(traineeRepository.findByUsername("Mason.Smith")).thenReturn(Optional.of(trainee));

        traineeService.toggleActive("Mason.Smith", "pass1234");

        assertThat(trainee.getUser().getIsActive()).isFalse();
    }

}
