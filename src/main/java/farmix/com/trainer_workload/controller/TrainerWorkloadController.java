package farmix.com.trainer_workload.controller;

import farmix.com.trainer_workload.dto.TrainerSummaryResponse;
import farmix.com.trainer_workload.dto.TrainerWorkloadRequest;
import farmix.com.trainer_workload.service.TrainerWorkloadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trainer-workloads")
public class TrainerWorkloadController {

    private final TrainerWorkloadService service;

    @PostMapping
    public ResponseEntity<Void> acceptWorkload(@Valid @RequestBody TrainerWorkloadRequest request) {
        log.debug("Accept trainer workload: trainer={}, action={}",
                request.trainerUsername(), request.actionType());
        service.apply(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{trainerUsername}")
    public ResponseEntity<TrainerSummaryResponse> getSummary(
            @PathVariable String trainerUsername,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        log.debug("Get trainer workload summary: trainer={}, year={}, month={}",
                trainerUsername, year, month);
        return ResponseEntity.ok(service.getSummary(trainerUsername, year, month));
    }
}
