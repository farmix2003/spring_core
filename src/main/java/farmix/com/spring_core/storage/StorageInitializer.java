package farmix.com.spring_core.storage;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.Training;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

@Component
public class StorageInitializer implements BeanPostProcessor {

    @Value("${storage.trainees.path}")
    private String traineesPath;

    @Value("${storage.trainers.path}")
    private String trainersPath;

    @Value("${storage.trainings.path}")
    private String trainingsPath;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName)
            throws BeansException {

        if (bean instanceof Storage storage) {
            loadTrainees(storage);
            loadTrainers(storage);
            loadTrainings(storage);
        }

        return bean;
    }

    private void loadTrainers(Storage storage) {
        try {
            InputStream stream = getClass()
                    .getClassLoader()
                    .getResourceAsStream(trainersPath);

            List<Trainer> trainers = Arrays.asList(
                    objectMapper.readValue(stream, Trainer[].class)
            );

            trainers.forEach(t ->
                    storage.getTrainers().put(t.getId(), t)
            );

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void loadTrainees(Storage storage) {
        try {
            InputStream stream = getClass()
                    .getClassLoader()
                    .getResourceAsStream(traineesPath);

            List<Trainee> trainees = Arrays.asList(
                    objectMapper.readValue(stream, Trainee[].class)
            );

            trainees.forEach(t ->
                    storage.getTrainees().put(t.getId(), t)
            );

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void loadTrainings(Storage storage) {
        try {
            InputStream stream = getClass()
                    .getClassLoader()
                    .getResourceAsStream(trainingsPath);

            List<Training> trainings = Arrays.asList(
                    objectMapper.readValue(stream, Training[].class)
            );

            trainings.forEach(t ->
                    storage.getTrainings().put(t.getId(), t)
            );

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}