package farmix.com.spring_core.actuator;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Status;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DatabaseHealthIndicatorTest {

    @Mock private SessionFactory sessionFactory;

    @InjectMocks private DatabaseHealthIndicator healthIndicator;

    @Test
    @DisplayName("health(): returns UP when session opens and SELECT 1 succeeds")
    void health_up_whenSessionOpens(){
        doAnswer(inv -> null).when(sessionFactory).openSession();

        Session mockSession = mock(Session.class);
        when(sessionFactory.openSession()).thenReturn(mockSession);
        doAnswer(inv -> null).when(mockSession).doWork(any());

        Health health = healthIndicator.health();

        assert health != null;
        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails()).containsKey("database");
        assertThat(health.getDetails().get("database")).isEqualTo("reachable");
    }
    @Test
    @DisplayName("health(): returns DOWN when SessionFactory throws")
    void health_down_whenSessionFactoryThrows() {
        when(sessionFactory.openSession())
                .thenThrow(new RuntimeException("Connection refused"));

        Health health = healthIndicator.health();

        assert health != null;
        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails()).containsKey("error");
        assertThat(health.getDetails().get("error")).isEqualTo("Connection refused");
    }

    @Test
    @DisplayName("health(): DOWN details include error message")
    void health_down_includesErrorMessage() {
        when(sessionFactory.openSession())
                .thenThrow(new RuntimeException("DB timeout"));

        Health health = healthIndicator.health();

        assert health != null;
        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails().get("database")).isEqualTo("unreachable");
        assertThat(health.getDetails().get("error")).isEqualTo("DB timeout");
    }
}
