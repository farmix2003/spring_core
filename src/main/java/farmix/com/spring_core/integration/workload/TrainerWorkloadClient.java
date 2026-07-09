package farmix.com.spring_core.integration.workload;

import farmix.com.spring_core.config.MicroserviceTokenProvider;
import farmix.com.spring_core.filter.TransactionIdFilter;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.Training;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class TrainerWorkloadClient {

    private final RestClient restClient;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;
    private final MicroserviceTokenProvider tokenProvider;

    public TrainerWorkloadClient(
            RestClient.Builder restClientBuilder,
            CircuitBreakerFactory<?, ?> circuitBreakerFactory,
            MicroserviceTokenProvider tokenProvider,
            @Value("${trainer-workload.service-url:http://trainer-workload-service}") String serviceUrl) {
        this.restClient = restClientBuilder.baseUrl(serviceUrl).build();
        this.circuitBreakerFactory = circuitBreakerFactory;
        this.tokenProvider = tokenProvider;
    }

    public void sendTrainingWorkload(Training training, TrainerWorkloadAction action) {
        Trainer trainer = training.getTrainer();
        TrainerWorkloadRequest request = new TrainerWorkloadRequest(
                trainer.getUser().getUsername(),
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                trainer.getUser().getIsActive(),
                training.getTrainingDate(),
                training.getTrainingDuration(),
                action);

        circuitBreakerFactory.create("trainerWorkload").run(
                () -> {
                    restClient.post()
                            .uri("/api/trainer-workloads")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProvider.generateServiceToken())
                            .header(TransactionIdFilter.TRANSACTION_ID_HEADER, currentTransactionId())
                            .body(request)
                            .retrieve()
                            .toBodilessEntity();
                    log.info("Trainer workload event delivered: trainer={}, action={}",
                            request.trainerUsername(), action);
                    return null;
                },
                throwable -> {
                    log.warn("Trainer workload service unavailable. action={}, trainer={}, reason={}",
                            action, request.trainerUsername(), throwable.getMessage());
                    return null;
                });
    }

    private String currentTransactionId() {
        String transactionId = MDC.get(TransactionIdFilter.TRANSACTION_ID_MDC_KEY);
        return transactionId == null ? "" : transactionId;
    }
}
