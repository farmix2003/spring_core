package farmix.com.spring_core.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import farmix.com.spring_core.dao.UserDAO;
import farmix.com.spring_core.exception.GlobalExceptionHandler;
import farmix.com.spring_core.facade.GymFacade;
import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.TrainingType;
import farmix.com.spring_core.model.User;
import farmix.com.spring_core.req_dto.TrainerRegistrationRequest;
import farmix.com.spring_core.req_dto.UpdateTrainerRequest;
import farmix.com.spring_core.service.TrainerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {

    @Mock private GymFacade facade;
    @Mock private UserDAO userRepository;

    @InjectMocks private TrainerController controller;

    private MockMvc      mockMvc;
    private ObjectMapper mapper;

    private User user;
    private Trainer trainer;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mapper = new ObjectMapper();

        user = User.builder()
                .id(2L).firstName("John").lastName("Doe")
                .username("John.Doe").password("secret1234").isActive(true).build();

        TrainingType spec = TrainingType.builder().id(1L).trainingTypeName("Yoga").build();
        trainer = Trainer.builder().id(1L).user(user).specialization(spec).build();
    }

    // ------------------------------------------------------------------ //
    //  POST /api/trainers/register
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("POST /register: valid request returns 201 with credentials")
    void register_success() throws Exception {
        TrainerRegistrationRequest req = new TrainerRegistrationRequest();
        req.setFirstName("John");
        req.setLastName("Doe");
        req.setSpecializationId(1L);

        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(facade.createTrainer("John", "Doe", 1L))
                .thenReturn(new TrainerService.TrainerCreationResult(trainer, "rawPassword123"));

        mockMvc.perform(post("/api/trainers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("John.Doe"))
                .andExpect(jsonPath("$.password").value("secret1234"));
    }

    @Test
    @DisplayName("POST /register: missing specialization returns 400")
    void register_missingSpecialization_returns400() throws Exception {
        TrainerRegistrationRequest req = new TrainerRegistrationRequest();
        req.setFirstName("John");
        req.setLastName("Doe");
        // specializationId missing

        mockMvc.perform(post("/api/trainers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /register: already a trainee returns 409")
    void register_alreadyTrainee_returns409() throws Exception {
        TrainerRegistrationRequest req = new TrainerRegistrationRequest();
        req.setFirstName("John");
        req.setLastName("Doe");
        req.setSpecializationId(1L);

        User existing = User.builder().username("John.Doe")
                .trainee(Trainee.builder().build()).build();
        when(userRepository.findByUsername("John.Doe")).thenReturn(Optional.of(existing));

        mockMvc.perform(post("/api/trainers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }

    // ------------------------------------------------------------------ //
    //  GET /api/trainers/{username}
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("GET /{username}: returns trainer profile")
    void getProfile_success() throws Exception {
        trainer.setTrainees(List.of());
        when(facade.getTrainerProfile("John.Doe", "secret1234"))
                .thenReturn(Optional.of(trainer));

        mockMvc.perform(get("/api/trainers/John.Doe")
                        .header("Authorization", "secret1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.specialization").value("Yoga"));
    }

    @Test
    @DisplayName("GET /{username}: unknown trainer returns 404")
    void getProfile_notFound_returns404() throws Exception {
        when(facade.getTrainerProfile("ghost", "pass")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/trainers/ghost")
                        .header("Authorization", "pass"))
                .andExpect(status().isNotFound());
    }

    // ------------------------------------------------------------------ //
    //  PUT /api/trainers
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("PUT /: valid update returns updated profile")
    void updateProfile_success() throws Exception {
        UpdateTrainerRequest req = new UpdateTrainerRequest();
        req.setUsername("John.Doe");
        req.setPassword("secret1234");
        req.setFirstName("Johnny");
        req.setLastName("Doe");
        req.setIsActive(true);

        trainer.setTrainees(List.of());
        when(facade.updateTrainer(eq("John.Doe"), eq("secret1234"),
                eq("Johnny"), eq("Doe"), isNull(), eq(true)))
                .thenReturn(trainer);

        mockMvc.perform(put("/api/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("John.Doe"));
    }

    @Test
    @DisplayName("PUT /: bad credentials returns 401")
    void updateProfile_badCredentials_returns401() throws Exception {
        UpdateTrainerRequest req = new UpdateTrainerRequest();
        req.setUsername("John.Doe");
        req.setPassword("wrong");
        req.setFirstName("Johnny");
        req.setLastName("Doe");
        req.setIsActive(true);

        when(facade.updateTrainer(any(), any(), any(), any(), any(), any()))
                .thenThrow(new SecurityException("Invalid credentials"));

        mockMvc.perform(put("/api/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }

    // ------------------------------------------------------------------ //
    //  PATCH /api/trainers/activate
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("PATCH /activate: valid request returns 200")
    void activateDeactivate_success() throws Exception {
        String body = """
                {"username":"John.Doe","password":"secret1234","isActive":false}
                """;

        doNothing().when(facade).toggleTrainerActive("John.Doe", "secret1234");

        mockMvc.perform(patch("/api/trainers/activate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }
}