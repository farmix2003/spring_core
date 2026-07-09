package farmix.com.spring_core.controller;

import farmix.com.spring_core.dao.TrainingTypeDAO;
import farmix.com.spring_core.facade.GymFacade;
import farmix.com.spring_core.metrics.GymMetrics;
import farmix.com.spring_core.req_dto.AddTrainingRequest;
import farmix.com.spring_core.res_dto.TrainingTypeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/trainings")
@RequiredArgsConstructor
@Tag(name = "Training", description = "Add trainings and retrieve training types")
public class TrainingController {

    private final GymFacade facade;
    private final TrainingTypeDAO trainingTypeRepository;
    private final GymMetrics gymMetrics;

    // ------------------------------------------------------------------ //
    //  14. Add Training
    // ------------------------------------------------------------------ //
    @Operation(summary = "Add a new training session",
            description = "Trainee must authenticate. The trainer workload service is updated after creation.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Training added"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Invalid trainee credentials")
    })
    @PostMapping
    public ResponseEntity<Void> addTraining(
            @Valid @RequestBody AddTrainingRequest request) {

        log.debug("Add training: trainee={}, trainer={}",
                request.getTraineeUsername(), request.getTrainerUsername());

        gymMetrics.incrementTrainingsAdded();
        facade.addTraining(
                request.getTraineeUsername(), request.getTraineePassword(),
                request.getTrainerUsername(),
                request.getTrainingName(),
                request.getTrainingTypeId(),
                request.getTrainingDate(),
                request.getTrainingDuration());

        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Cancel/delete a training session")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Training deleted"),
            @ApiResponse(responseCode = "404", description = "Training not found")
    })
    @DeleteMapping("/{trainingId}")
    public ResponseEntity<Void> deleteTraining(@PathVariable Long trainingId) {
        log.debug("Delete training: id={}", trainingId);
        facade.deleteTraining(trainingId);
        return ResponseEntity.noContent().build();
    }

    // ------------------------------------------------------------------ //
    //  17. Get Training Types
    // ------------------------------------------------------------------ //
    @Operation(summary = "Get all training types (read-only constant list)")
    @ApiResponse(responseCode = "200", description = "List of training types")
    @GetMapping("/types")
    public ResponseEntity<List<TrainingTypeResponse>> getTrainingTypes() {
        log.debug("Get all training types");

        List<TrainingTypeResponse> types = trainingTypeRepository.findAll().stream()
                .map(t -> new TrainingTypeResponse(t.getId(), t.getTrainingTypeName()))
                .toList();

        return ResponseEntity.ok(types);
    }
}
