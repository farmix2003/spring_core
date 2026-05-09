package farmix.com.spring_core;

import farmix.com.spring_core.config.AppConfig;
import farmix.com.spring_core.facade.GymFacade;
import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.service.TraineeService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;

@SpringBootApplication
public class SpringCoreApplication {

    public static void main(String[] args) {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        GymFacade facade = context.getBean(GymFacade.class);

        Trainee trainee = new Trainee();
        trainee.setFirstName("John");
        trainee.setLastName("Smith");
        trainee.setAddress("123 Main St.");
        trainee.setDateOfBirth(LocalDate.parse("1990-01-01"));

        Trainee saved = facade.createTrainee(trainee);

        System.out.println(saved.getUsername());
        System.out.println(saved.getPassword());


        TraineeService traineeService =
                context.getBean(TraineeService.class);

        System.out.println(traineeService.findAll());
        context.close();
    }

}
