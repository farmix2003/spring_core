package farmix.com.spring_core.service;

import farmix.com.spring_core.dao.TrainingDAO;
import farmix.com.spring_core.model.Training;
import farmix.com.spring_core.model.TrainingType;
import farmix.com.spring_core.service.impl.TrainingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainingServiceTest {

    @Mock
    private TrainingDAO trainingDAO;

    @InjectMocks
    private TrainingServiceImpl trainingService;

    @Test
    void shouldCreateTraining(){
        Training training = new Training();
        training.setId(1L);
        training.setTrainingName("Java Basics");
        training.setTrainingType(new TrainingType("Online"));
        training.setTraineeId(1L);
        training.setTrainerId(1L);
        training.setTrainingDate(LocalDate.of(2026, 5, 4));
        training.setDuration(10);

        when(trainingDAO.save(training)).thenReturn(training);

        trainingService.createTraining(training);

        verify(trainingDAO, times(1)).save(any(Training.class));
        assertEquals("Java Basics", training.getTrainingName());
        assertEquals("Online", training.getTrainingType().getName());
        assertEquals(1L, training.getTraineeId());
        assertEquals(1L, training.getTrainerId());
        assertEquals(LocalDate.of(2026,5,4), training.getTrainingDate());
        assertEquals(10, training.getDuration());
    }

    @Test
    void shouldFindTrainingById(){
        trainingService.getTrainingById(1L);
        verify(trainingDAO, times(1)).findById(1L);
    }

    @Test
    void shouldDeleteTrainingById(){
        trainingService.deleteTrainingById(1L);
        verify(trainingDAO, times(1)).deleteById(1L);
    }
}
