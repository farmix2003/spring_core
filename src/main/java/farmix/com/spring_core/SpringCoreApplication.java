package farmix.com.spring_core;

import farmix.com.spring_core.dao.TrainingTypeDAO;
import farmix.com.spring_core.model.TrainingType;
import jakarta.transaction.Transactional;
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
     * TrainingTypes are read-only from the application — never updated via code.
     * Runs inside a transaction so the inserts are committed before the app starts.
     */
    @Bean
    @Transactional
    CommandLineRunner seedTrainingTypes(TrainingTypeDAO repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(TrainingType.builder().trainingTypeName("Yoga").build());
                repo.save(TrainingType.builder().trainingTypeName("Zumba").build());
                repo.save(TrainingType.builder().trainingTypeName("Strength").build());
                repo.save(TrainingType.builder().trainingTypeName("Cardio").build());
                repo.save(TrainingType.builder().trainingTypeName("Pilates").build());
                log.info("Seeded {} training types", repo.count());
            }
        };
}
}
