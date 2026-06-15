package farmix.com.spring_core.actuator;

import farmix.com.spring_core.dao.TrainingTypeDAO;
import farmix.com.spring_core.service.TrainingTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component("gymService")
public class GymServiceHealthIndicator implements HealthIndicator {

    private final TrainingTypeService  trainingTypeService;

    @Override
    public @Nullable Health health() {
        try{
            long count = trainingTypeService.count();

            if(count == 0){
                log.info("GymService health check: TrainingType table is empty — seeding may have failed");
                return Health.down()
                        .withDetail("trainingTypes", "Table is empty")
                        .withDetail("hint", "seed data may not have loaded")
                        .build();
            }
            log.debug("GymService health check passed: {} training types found", count);
            return Health.up()
                    .withDetail("trainingTypes", count + " types available")
                    .withDetail("serviceLayer", "operational")
                    .build();
        }catch (Exception e){
            log.error("GymService health check failed", e);
            return Health.down()
                    .withDetail("serviceLayer", "unavailable")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
