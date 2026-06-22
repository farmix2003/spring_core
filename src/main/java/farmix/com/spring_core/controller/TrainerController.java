package farmix.com.spring_core.controller;

import farmix.com.spring_core.config.JwtTokenProvider;
import farmix.com.spring_core.dao.UserDAO;
import farmix.com.spring_core.exception.ConflictException;
import farmix.com.spring_core.exception.ResourceNotFoundException;
import farmix.com.spring_core.facade.GymFacade;
import farmix.com.spring_core.metrics.GymMetrics;
import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.Training;
import farmix.com.spring_core.req_dto.ActivateDeactivateRequest;
import farmix.com.spring_core.req_dto.TrainerRegistrationRequest;
import farmix.com.spring_core.req_dto.UpdateTrainerRequest;
import farmix.com.spring_core.res_dto.*;
import farmix.com.spring_core.service.TraineeService;
import farmix.com.spring_core.service.TrainerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/trainers")
@RequiredArgsConstructor
public class TrainerController {

    private final GymFacade gymFacade;
    private final UserDAO userDAO;
    private final GymMetrics gymMetrics;
    private final JwtTokenProvider jwtTokenProvider;

    @Operation(summary = "Register a new trainer",
            description = "Creates a new trainer profile and auto-generates username and password")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Trainer registered successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "409", description = "User already registered as trainee")
    })
    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(
            @Valid @RequestBody TrainerRegistrationRequest request) {

        log.debug("Registering trainer: {} {}", request.getFirstName(), request.getLastName());

        gymMetrics.incrementTrainerRegistrations();
        TrainerService.TrainerCreationResult result = gymFacade.createTrainer(
                request.getFirstName(),
                request.getLastName(),
                request.getSpecializationId()
        );

        Trainer trainer = result.trainer();
        String password = result.rawPassword();

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                trainer.getUser().getUsername(), null,
                List.of(new SimpleGrantedAuthority("ROLE_TRAINER")));
        String token = jwtTokenProvider.generateToken(authentication);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RegistrationResponse(
                        trainer.getUser().getUsername(),
                        password,
                        token
                        ));
    }

    @Operation(summary = "Get trainer profile by username")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile returned"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainer not found")
    })
    @GetMapping("/{username}")
    public ResponseEntity<TrainerProfileResponse> getProfile(@PathVariable String username) {
        requireSameAuthenticatedUser(username);

        log.debug("Get trainer profile: username={}", username);

        Trainer trainer = gymMetrics.getTrainerProfileFetchTimer().record(() ->
                gymFacade.getTrainerProfile(username)
                        .orElseThrow(() -> new ResourceNotFoundException("Trainer not found: " + username)));

        return ResponseEntity.ok(toProfileResponse(trainer));
    }

    @Operation(summary = "Update trainer profile (specialization is read-only)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PutMapping
    public ResponseEntity<UpdateTrainerProfileResponse> updateProfile(
            @Valid @RequestBody UpdateTrainerRequest request) {

        log.debug("Update trainer profile: username={}", request.getUsername());

        // specialization is read-only — pass null so the service leaves it unchanged
        Trainer trainer = gymFacade.updateTrainer(
                request.getUsername(), request.getPassword(),
                request.getFirstName(), request.getLastName(),
                null, request.getIsActive());

        return ResponseEntity.ok(toUpdateResponse(trainer));
    }

    @Operation(summary = "Get trainer's training list with optional filters")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List returned"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @GetMapping("/{username}/trainings")
    public ResponseEntity<List<TrainingResponse>> getTrainings(
            @PathVariable String username,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String traineeName) {
        requireSameAuthenticatedUser(username);

        log.debug("Get trainings for trainer: username={}", username);

        List<Training> trainings = gymFacade.getTrainerTrainings(username, from, to, traineeName);

        List<TrainingResponse> response = trainings.stream()
                .map(t -> new TrainingResponse(
                        t.getTrainingName(),
                        t.getTrainingDate(),
                        t.getTrainingType().getTrainingTypeName(),
                        t.getTrainingDuration(),
                        t.getTrainee().getUser().getFirstName() + " " +
                                t.getTrainee().getUser().getLastName()))
                .toList();

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Toggle trainer active status (not idempotent)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status toggled"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PatchMapping("/activate")
    public ResponseEntity<Void> activateDeactivate(
            @Valid @RequestBody ActivateDeactivateRequest request) {

        log.debug("Toggle active for trainer: username={}", request.getUsername());
        gymFacade.toggleTrainerActive(request.getUsername(), request.getPassword());
        return ResponseEntity.ok().build();
    }

    private TrainerProfileResponse toProfileResponse(Trainer trainer) {
        String spec = trainer.getSpecialization() != null
                ? trainer.getSpecialization().getTrainingTypeName() : null;

        List<TraineeSummaryResponse> trainees = trainer.getTrainees().stream()
                .map(this::toTraineeSummary)
                .toList();

        return new TrainerProfileResponse(
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                spec,
                trainer.getUser().getIsActive(),
                trainees);
    }

    private UpdateTrainerProfileResponse toUpdateResponse(Trainer trainer) {
        String spec = trainer.getSpecialization() != null
                ? trainer.getSpecialization().getTrainingTypeName() : null;

        List<TraineeSummaryResponse> trainees = trainer.getTrainees().stream()
                .map(this::toTraineeSummary)
                .toList();

        return new UpdateTrainerProfileResponse(
                trainer.getUser().getUsername(),
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                spec,
                trainer.getUser().getIsActive(),
                trainees);
    }

    private TraineeSummaryResponse toTraineeSummary(Trainee t) {
        return new TraineeSummaryResponse(
                t.getUser().getUsername(),
                t.getUser().getFirstName(),
                t.getUser().getLastName());
    }

    private void requireSameAuthenticatedUser(String username) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !username.equals(authentication.getName())) {
            throw new SecurityException("Authenticated user cannot access trainer: " + username);
        }
    }

    private void validateNotAlreadyTrainee(String firstName, String lastName) {
        String base = firstName.trim() + "." + lastName.trim();
        userDAO.findByUsername(base).ifPresent(u -> {
            if (u.getTrainee() != null) {
                throw new ConflictException(
                        "User is already registered as a trainee: " + base);
            }
        });
    }

}
