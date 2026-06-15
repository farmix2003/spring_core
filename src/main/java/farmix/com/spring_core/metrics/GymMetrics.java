package farmix.com.spring_core.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class GymMetrics {

    private final Counter traineeRegistrations;
    private final Counter trainerRegistrations;
    private final Counter trainingsAdded;
    private final Counter loginSuccess;
    private final Counter loginFailure;

    private final Timer traineeProfileFetchTimer;
    private final Timer trainerProfileFetchTimer;

    public GymMetrics(MeterRegistry registry) {
        this.traineeRegistrations = Counter.builder("gym.trainee.registrations")
                .description("Total number of trainee registrations")
                .register(registry);

        this.trainerRegistrations = Counter.builder("gym.trainer.registrations")
                .description("Total number of trainer registrations")
                .register(registry);

        this.trainingsAdded = Counter.builder("gym.trainings.added")
                .description("Total number of training sessions added")
                .register(registry);

        this.loginSuccess = Counter.builder("gym.login.attempts")
                .description("Total login attempts")
                .tag("success", "true")
                .register(registry);

        this.loginFailure = Counter.builder("gym.login.attempts")
                .description("Total login attempts")
                .tag("success", "false")
                .register(registry);

        this.traineeProfileFetchTimer = Timer.builder("gym.trainee.profile.fetch")
                .description("Time taken to fetch a trainee profile")
                .register(registry);

        this.trainerProfileFetchTimer = Timer.builder("gym.trainer.profile.fetch")
                .description("Time taken to fetch a trainer profile")
                .register(registry);

        log.info("GymMetrics registered: counters and timers initialized");
    }

    public void incrementTraineeRegistrations() {
        traineeRegistrations.increment();
        log.debug("Metric incremented: gym.trainee.registrations");
    }

    public void incrementTrainerRegistrations() {
        trainerRegistrations.increment();
        log.debug("Metric incremented: gym.trainer.registrations");
    }

    public void incrementTrainingsAdded() {
        trainingsAdded.increment();
        log.debug("Metric incremented: gym.trainings.added");
    }

    public void recordLoginSuccess() {
        loginSuccess.increment();
        log.debug("Metric incremented: gym.login.attempts[success=true]");
    }

    public void recordLoginFailure() {
        loginFailure.increment();
        log.debug("Metric incremented: gym.login.attempts[success=false]");
    }

    public Timer getTraineeProfileFetchTimer() {
        return traineeProfileFetchTimer;
    }

    public Timer getTrainerProfileFetchTimer() {
        return trainerProfileFetchTimer;
    }

}
