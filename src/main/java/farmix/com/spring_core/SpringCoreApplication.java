package farmix.com.spring_core;

import farmix.com.spring_core.service.TrainingTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;


@Slf4j
@SpringBootApplication
public class SpringCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringCoreApplication.class, args);
    }

    /**
     * Seeds the constant TrainingType table on first startup.
     * Delegates to TrainingTypeService.seedTrainingTypes() which executes within a transactional context.
     */
    @Bean
    CommandLineRunner seedTrainingTypes(TrainingTypeService trainingTypeService) {
        return args -> {
            trainingTypeService.seedTrainingTypes();
            log.info("=== DEBUG: SecurityConfig bean loaded, matchers registered ===");
        };
    }
}
