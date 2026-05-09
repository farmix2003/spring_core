package farmix.com.spring_core.service;

import farmix.com.spring_core.dao.TrainerDAO;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.service.impl.TrainerServiceImpl;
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
public class TrainerServiceTest {

    @Mock
    private TrainerDAO trainerDAO;

    @Mock
    private PasswordGenerator passwordGenerator;

    @Mock
    private UsernameGenerator usernameGenerator;

    @InjectMocks
    private TrainerServiceImpl trainerService;

   @Test
    public void shouldCreateTrainee() {
        Trainer trainer = new Trainer();
        trainer.setSpecialization("Java");
        trainer.setFirstName("Jane");
        trainer.setLastName("Smith");

        when(trainerDAO.findAll()).thenReturn(List.of());
        when(passwordGenerator.generatePassword()).thenReturn("password123");
        when(usernameGenerator.generateUsername(any(), any(), any())).thenReturn("Jane.Smith");

        trainerService.save(trainer);

        verify(trainerDAO, times(1)).save(any(Trainer.class));
        assertEquals("Jane.Smith", trainer.getUsername());
        assertEquals("password123", trainer.getPassword());
        assertEquals("Java",trainer.getSpecialization());
   }

   @Test
   void shouldUpdateTrainer() {

       Trainer updatedTrainer = new Trainer();
       updatedTrainer.setId(1L);
       updatedTrainer.setSpecialization("Python");
       updatedTrainer.setFirstName("Jane");
       updatedTrainer.setLastName("Smith");

       trainerService.update(updatedTrainer);

       verify(trainerDAO, times(1))
               .update(updatedTrainer);
   }

   @Test
    void shouldDeleteTrainer() {
        trainerService.delete(1L);
        verify(trainerDAO, times(1)).deleteById(1L);
   }

   @Test
    void shouldFindTrainerById() {
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        trainer.setSpecialization("Java");
        trainer.setFirstName("Jane");
        trainer.setLastName("Smith");

        when(trainerDAO.findById(1L)).thenReturn(Optional.of(trainer));

        Trainer foundTrainer = trainerService.findById(1L);

        verify(trainerDAO, times(1)).findById(1L);
        assertEquals(trainer, foundTrainer);
    }
}
