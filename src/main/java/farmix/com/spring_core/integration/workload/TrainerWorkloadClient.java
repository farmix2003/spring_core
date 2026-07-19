package farmix.com.spring_core.integration.workload;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrainerWorkloadClient {

    private final JmsTemplate jmsTemplate;

    @Value("${trainer-workload.queue}")
    private String queue;

    public void sendTrainingWorkload(TrainerWorkloadRequest request) {
        jmsTemplate.convertAndSend(queue, request);
        log.info("Trainer workload message sent: trainer={}, action={}",
                request.trainerUsername(), request.actionType());
    }
}
