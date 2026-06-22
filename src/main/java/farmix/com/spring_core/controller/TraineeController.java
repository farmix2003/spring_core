package farmix.com.spring_core.controller;

import farmix.com.spring_core.config.JwtTokenProvider;
import farmix.com.spring_core.dao.TraineeDAO;
import farmix.com.spring_core.dao.UserDAO;
import farmix.com.spring_core.exception.ConflictException;
import farmix.com.spring_core.exception.ResourceNotFoundException;
import farmix.com.spring_core.facade.GymFacade;
import farmix.com.spring_core.metrics.GymMetrics;
import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.Training;
import farmix.com.spring_core.req_dto.ActivateDeactivateRequest;
import farmix.com.spring_core.req_dto.TraineeRegistrationRequest;
import farmix.com.spring_core.req_dto.UpdateTraineeRequest;
import farmix.com.spring_core.req_dto.UpdateTraineeTrainersRequest;
import farmix.com.spring_core.res_dto.*;
import farmix.com.spring_core.service.TraineeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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

@RestController
@Slf4j
@RequestMapping("/api/trainees")
@RequiredArgsConstructor
@Tag(name = "Trainee", description = "Trainee registration, profile management, and training operations")
public class TraineeController {

    private final GymFacade gymFacade;
    private final UserDAO  userDAO;
    private final TraineeDAO traineeDAO;
    private final GymMetrics gymMetrics;
    private final JwtTokenProvider jwtTokenProvider;

    @Operation(summary = "Register a new trainee",
            description = "Creates a new trainee profile and auto-generates username and password")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Trainee registered successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "409", description = "User already registered as trainer")
    })
    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody TraineeRegistrationRequest traineeRegistrationRequest) {
        log.debug("Registering trainee: {} {}", traineeRegistrationRequest.getFirstName(), traineeRegistrationRequest.getLastName());
        gymMetrics.incrementTraineeRegistrations();

        TraineeService.TraineeCreationResult result = gymFacade.createTrainee(
                traineeRegistrationRequest.getFirstName(),
                traineeRegistrationRequest.getLastName(),
                traineeRegistrationRequest.getDateOfBirth(),
                traineeRegistrationRequest.getAddress()
        );

        Trainee trainee = result.trainee();
        String  rawPassword = result.rawPassword();

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                trainee.getUser().getUsername(), null,
                List.of(new SimpleGrantedAuthority("ROLE_TRAINEE")));
        String token = jwtTokenProvider.generateToken(authentication);

        return ResponseEntity.status(HttpStatus.CREATED).body(new RegistrationResponse(
                trainee.getUser().getUsername(),
                rawPassword,
                token
        ));
    }
    @Operation(summary = "Get trainee profile by username")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee profile retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    @GetMapping("/{username}")
    public ResponseEntity<TraineeProfileResponse> getTraineeProfile(@PathVariable String username) {
       requireSameAuthenticatedUser(username);
       log.debug("Get trainee profile by username: {}", username);
       Trainee trainee = gymMetrics.getTraineeProfileFetchTimer().record(() ->
           gymFacade.getTraineeProfile(username)
                   .orElseThrow(() -> new ResourceNotFoundException("Trainee not found"+username))
               );
       return ResponseEntity.ok(toProfileResponse(trainee));
    }

    @Operation(summary = "Update trainee profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee profile updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    @PutMapping
    public ResponseEntity<UpdateTraineeProfileResponse> updateTrainee(@Valid @RequestBody UpdateTraineeRequest req){
        log.debug("Update trainee profile: {} {}", req.getUsername(), req.getPassword());
        Trainee trainee = gymFacade.updateTrainee(
                req.getUsername(),
                req.getPassword(),
                req.getFirstName(),
                req.getLastName(),
                req.getDateOfBirth(),
                req.getAddress(),
                req.getIsActive());
        return ResponseEntity.ok(toUpdateResponse(trainee));
    }

    @Operation(summary = "Delete trainee profile (hard delete, cascades trainings)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Trainee profile deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    @DeleteMapping("/{username}")
    public ResponseEntity<Void> deleteProfile(@PathVariable String username, @RequestHeader("Authorization") String password){
       log.debug("Delete trainee profile by username: {} {}", username, password);
       gymFacade.deleteTrainee(username, password);
       return ResponseEntity.ok().build();
    }

    @Operation(summary = "Get active trainers not assigned to this trainee")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of available trainers retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    @GetMapping("/{username}/unassigned-trainers")
    public ResponseEntity<List<TrainerSummaryResponse>> getUnassignedTrainers(@PathVariable String username){
       requireSameAuthenticatedUser(username);
       log.debug("Get unassigned trainers for trainee: {}", username);
       List<Trainer> trainers = gymFacade.getUnassignedTrainers(username);
       List<TrainerSummaryResponse> res = trainers.stream()
               .map(this::toTrainerSummary)
               .toList();
       return ResponseEntity.ok(res);
    }

    @Operation(summary = "Replace the trainee's list of assigned trainers")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee's trainers list updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    @PutMapping("/trainers")
    public ResponseEntity<List<TrainerSummaryResponse>> updateTrainers(@Valid @RequestBody UpdateTraineeTrainersRequest req){
        log.debug("Update trainee's trainers list: {} {}", req.getTraineeUsername(), req.getPassword());
        List<Long> trainerIds = req.getTrainerUsernames().stream()
                .map(u -> traineeDAO.findByUsername(u).orElseThrow(() -> new ResourceNotFoundException("Trainee not found: " + u)).getId())
                .toList();
        Trainee trainee = gymFacade.updateTraineeTrainers(
                req.getTraineeUsername(),
                req.getPassword(),
                trainerIds);
        List<TrainerSummaryResponse> res = trainee.getTrainers().stream()
                .map(this::toTrainerSummary)
                .toList();
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Get trainee's training list with optional filters")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainee's training list retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - invalid credentials"),
            @ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    @GetMapping("/{username}/trainings")
    public ResponseEntity<List<TrainingResponse>> getTrainings(@PathVariable String username,
                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate fromDate,
                                                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDate toDate,
                                                               @RequestParam(required = false) String trainerName,
                                                               @RequestParam(required = false) String trainingTypeName
                                              ){
        requireSameAuthenticatedUser(username);
        log.debug("Get trainee's training list with filters: {}", username);
        List<Training> res = gymFacade.getTraineeTrainings(username, fromDate, toDate, trainerName, trainingTypeName);
        List<TrainingResponse> response = res.stream()
                .map(t -> new TrainingResponse(
                        t.getTrainingName(),
                        t.getTrainingDate(),
                        t.getTrainingType().getTrainingTypeName(),
                        t.getTrainingDuration(),
                        t.getTrainer() != null ? t.getTrainer().getUser().getFirstName() + " " + t.getTrainer().getUser().getLastName() : null
                ))
                .toList();
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Toggle trainee active status (not idempotent)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status toggled"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PatchMapping("/activate")
    public ResponseEntity<Void> activateDeactivate(
            @Valid @RequestBody ActivateDeactivateRequest request) {

        log.debug("Toggle active for trainee: username={}", request.getUsername());
        gymFacade.toggleTraineeActive(request.getUsername(), request.getPassword());
        return ResponseEntity.ok().build();
    }

    private UpdateTraineeProfileResponse toUpdateResponse(Trainee trainee) {
        List<TrainerSummaryResponse> trainers = trainee.getTrainers()
                .stream()
                .map(this::toTrainerSummary)
                .toList();
        return new UpdateTraineeProfileResponse(
                trainee.getUser().getUsername(),
                trainee.getUser().getFirstName(),
                trainee.getUser().getLastName(),
                trainee.getDateOfBirth(),
                trainee.getAddress(),
                trainee.getUser().getIsActive(),
                trainers);
    }

    private TrainerSummaryResponse toTrainerSummary(Trainer trainer) {
        String spec = trainer.getSpecialization() != null ?
                trainer.getSpecialization().getTrainingTypeName() : null;
        return new TrainerSummaryResponse(
                trainer.getUser().getUsername(),
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                spec
        );
    }

    private void requireSameAuthenticatedUser(String username) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !username.equals(authentication.getName())) {
            throw new SecurityException("Authenticated user cannot access trainee: " + username);
        }
    }

    private void validateNotAlreadyTrainer(@NotBlank(message = "First name is required") String firstName, @NotBlank(message = "Last name is required") String lastName) {

        String base = firstName.trim() + "." + lastName.trim();
        userDAO.findByUsername(base).ifPresent(u -> {
            if (u.getTrainer() != null) {
                throw new ConflictException(
                        "User is already registered as a trainer: " + base);
            }
        });}
    private TraineeProfileResponse toProfileResponse(Trainee trainee) {
        List<TrainerSummaryResponse> trainers = trainee.getTrainers().stream()
                .map(this::toTrainerSummary)
                .toList();
        return new TraineeProfileResponse(
                trainee.getUser().getFirstName(),
                trainee.getUser().getLastName(),
                trainee.getDateOfBirth(),
                trainee.getAddress(),
                trainee.getUser().getIsActive(),
                trainers);
    }
}
