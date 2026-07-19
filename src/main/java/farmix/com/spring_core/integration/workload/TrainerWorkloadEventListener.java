package farmix.com.spring_core.integration.workload;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TrainerWorkloadEventListener {

    private final TrainerWorkloadClient trainerWorkloadClient;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendAfterCommit(TrainerWorkloadEvent event) {
        trainerWorkloadClient.sendTrainingWorkload(event.request());
    }
}
