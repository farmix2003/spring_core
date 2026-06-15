package farmix.com.spring_core.actuator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Slf4j
@Component("database")
@RequiredArgsConstructor
public class DatabaseHealthIndicator implements HealthIndicator {

    private final SessionFactory  sessionFactory;

    @Override
    public @Nullable Health health() {

        try{
            sessionFactory.openSession().doWork(connection -> {
                try (var statement = connection.createStatement()) {
                    statement.execute("SELECT 1");
                }
            });
            log.debug("Database health check complete");
            return Health.up()
                    .withDetail("database", "reachable")
                    .withDetail("sessionFactory", "open")
                    .build();
        }catch (Exception e) {
            log.error("Database health check failed: {}", e.getMessage());
            return Health.down()
                    .withDetail("database", "unreachable")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
