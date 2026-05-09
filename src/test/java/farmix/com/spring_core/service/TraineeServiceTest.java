package farmix.com.spring_core.service;

import farmix.com.spring_core.dao.TraineeDAO;
import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.service.impl.TraineeServiceImpl;
import farmix.com.spring_core.utils.PasswordGenerator;
import farmix.com.spring_core.utils.UsernameGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TraineeServiceTest {

    @Mock
    private TraineeDAO traineeDAO;

    @Mock
    private PasswordGenerator passwordGenerator;

    @Mock
    private UsernameGenerator usernameGenerator;

    @InjectMocks
    private TraineeServiceImpl traineeService;

    @Test
    void shouldCreateNewTrainee() {
        Trainee trainee = new Trainee();
        trainee.setFirstName("John");
        trainee.setLastName("Doe");

        when(traineeDAO.findAll()).thenReturn(List.of());

        when(passwordGenerator.generatePassword()).thenReturn("abcd123456");
        when(usernameGenerator.generateUsername(any(), any(), any())).thenReturn("John.Doe");

        traineeService.save(trainee);

        verify(traineeDAO, times(1)).save(any(Trainee.class));

        assertEquals("John.Doe", trainee.getUsername());
        assertEquals("abcd123456", trainee.getPassword());
    }

    @Test
    void shouldDeleteTrainee() {
        traineeService.delete(1L);
        verify(traineeDAO, times(1)).deleteById(1L);

    }

    @Test
    void shouldUpdateTrainee() {
        Trainee trainee = new Trainee();
        trainee.setId(1L);

        traineeService.update(trainee);

        verify(traineeDAO).update(trainee);

    }
}
