package farmix.com.spring_core.actuator;

import farmix.com.spring_core.metrics.GymMetrics;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class GymMetricsTest {

    private MeterRegistry registry;
    private GymMetrics metrics;

    @BeforeEach
    void setUp() {
        // SimpleMeterRegistry is an in-memory registry — no Prometheus needed for tests
        registry = new SimpleMeterRegistry();
        metrics  = new GymMetrics(registry);
    }

    @Test
    @DisplayName("incrementTraineeRegistrations: counter increases by 1")
    void traineeRegistrations_incrementsByOne() {
        metrics.incrementTraineeRegistrations();
        metrics.incrementTraineeRegistrations();

        Counter counter = registry.get("gym.trainee.registrations").counter();
        assertThat(counter.count()).isEqualTo(2.0);
    }

    @Test
    @DisplayName("incrementTrainerRegistrations: counter increases by 1")
    void trainerRegistrations_incrementsByOne() {
        metrics.incrementTrainerRegistrations();

        Counter counter = registry.get("gym.trainer.registrations").counter();
        assertThat(counter.count()).isEqualTo(1.0);
    }

    @Test
    @DisplayName("incrementTrainingsAdded: counter increases correctly")
    void trainingsAdded_incrementsCorrectly() {
        metrics.incrementTrainingsAdded();
        metrics.incrementTrainingsAdded();
        metrics.incrementTrainingsAdded();

        Counter counter = registry.get("gym.trainings.added").counter();
        assertThat(counter.count()).isEqualTo(3.0);
    }

    @Test
    @DisplayName("recordLoginSuccess: success counter increases")
    void loginSuccess_incrementsSuccessCounter() {
        metrics.recordLoginSuccess();
        metrics.recordLoginSuccess();

        double count = registry.get("gym.login.attempts")
                .tag("success", "true")
                .counter().count();
        assertThat(count).isEqualTo(2.0);
    }

    @Test
    @DisplayName("recordLoginFailure: failure counter increases")
    void loginFailure_incrementsFailureCounter() {
        metrics.recordLoginFailure();

        double count = registry.get("gym.login.attempts")
                .tag("success", "false")
                .counter().count();
        assertThat(count).isEqualTo(1.0);
    }

    @Test
    @DisplayName("login counters are independent — success does not affect failure")
    void loginCounters_areIndependent() {
        metrics.recordLoginSuccess();
        metrics.recordLoginSuccess();
        metrics.recordLoginFailure();

        double success = registry.get("gym.login.attempts").tag("success", "true").counter().count();
        double failure = registry.get("gym.login.attempts").tag("success", "false").counter().count();

        assertThat(success).isEqualTo(2.0);
        assertThat(failure).isEqualTo(1.0);
    }
    @Test
    @DisplayName("traineeProfileFetchTimer: timer is registered and records time")
    void traineeProfileFetchTimer_recordsTime() {
        Timer timer = metrics.getTraineeProfileFetchTimer();

        timer.record(() -> {
            // simulate some work
        });

        assertThat(timer.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("trainerProfileFetchTimer: timer is registered and records time")
    void trainerProfileFetchTimer_recordsTime() {
        Timer timer = metrics.getTrainerProfileFetchTimer();

        timer.record(() -> {});

        assertThat(timer.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("all metrics start at zero")
    void allMetrics_startAtZero() {
        assertThat(registry.get("gym.trainee.registrations").counter().count()).isZero();
        assertThat(registry.get("gym.trainer.registrations").counter().count()).isZero();
        assertThat(registry.get("gym.trainings.added").counter().count()).isZero();
        assertThat(registry.get("gym.login.attempts").tag("success", "true").counter().count()).isZero();
        assertThat(registry.get("gym.login.attempts").tag("success", "false").counter().count()).isZero();
    }

}
