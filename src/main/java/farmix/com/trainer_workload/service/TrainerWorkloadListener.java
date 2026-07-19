package farmix.com.trainer_workload.service;

import farmix.com.trainer_workload.dto.TrainerWorkloadRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class TrainerWorkloadListener {

    private final TrainerWorkloadService service;
    private final Validator validator;

    @JmsListener(destination = "${trainer-workload.queue}")
    public void receiveMessage(TrainerWorkloadRequest req) {
        if (req == null) {
            throw new IllegalArgumentException("Trainer workload message must not be null");
        }

        log.info("Received TrainerWorkloadRequest: trainer={}, action={}",
                req.trainerUsername(), req.actionType());

        Set<ConstraintViolation<TrainerWorkloadRequest>> violations = validator.validate(req);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        service.apply(req);
    }
}
