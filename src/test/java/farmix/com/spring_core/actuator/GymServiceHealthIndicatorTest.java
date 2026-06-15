package farmix.com.spring_core.actuator;

import farmix.com.spring_core.dao.TrainingTypeDAO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Status;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GymServiceHealthIndicatorTest {

    @Mock
    private TrainingTypeDAO trainingTypeDAO;

    @InjectMocks
    private GymServiceHealthIndicator indicator;

    @Test
    @DisplayName("health(): returns UP when training types are seeded")
    void health_up_whenTrainingTypesExist() {
        when(trainingTypeDAO.count()).thenReturn(5L);

        Health health = indicator.health();

        assert health != null;
        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails().get("serviceLayer")).isEqualTo("operational");
        assertThat(health.getDetails().get("trainingTypes").toString()).contains("5");
    }

    @Test
    @DisplayName("health(): returns DOWN when training type table is empty")
    void health_down_whenTableEmpty() {
        when(trainingTypeDAO.count()).thenReturn(0L);

        Health health = indicator.health();

        assert health != null;
        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails().get("trainingTypes")).isEqualTo("Table is empty");
    }

    @Test
    @DisplayName("health(): returns DOWN when repository throws")
    void health_down_whenRepositoryThrows() {
        when(trainingTypeDAO.count())
                .thenThrow(new RuntimeException("DAO error"));

        Health health = indicator.health();

        assert health != null;
        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails().get("serviceLayer")).isEqualTo("unavailable");
        assertThat(health.getDetails().get("error")).isEqualTo("DAO error");
    }

}
