package farmix.com.spring_core.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import farmix.com.spring_core.dao.TrainerDAO;
import farmix.com.spring_core.dao.UserDAO;
import farmix.com.spring_core.exception.GlobalExceptionHandler;
import farmix.com.spring_core.facade.GymFacade;
import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.User;
import farmix.com.spring_core.req_dto.TraineeRegistrationRequest;
import farmix.com.spring_core.req_dto.UpdateTraineeRequest;
import farmix.com.spring_core.service.TraineeService;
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
class TraineeControllerTest {

    @Mock private GymFacade facade;
    @Mock private UserDAO userRepository;
    @Mock private TrainerDAO trainerRepository;

    @InjectMocks private TraineeController controller;

    private MockMvc mockMvc;
    private ObjectMapper mapper;

    private User user;
    private Trainee trainee;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        user = User.builder()
                .id(1L).firstName("Alice").lastName("Smith")
                .username("Alice.Smith").password("pass123456").isActive(true).build();

        trainee = Trainee.builder().id(1L).user(user).build();
    }

    // ------------------------------------------------------------------ //
    //  POST /api/trainees/register
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("POST /register: valid request returns 201 with username and password")
    void register_success() throws Exception {
        TraineeRegistrationRequest req = new TraineeRegistrationRequest();
        req.setFirstName("Alice");
        req.setLastName("Smith");

        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(facade.createTrainee("Alice", "Smith", null, null))
                .thenReturn(new TraineeService.TraineeCreationResult(trainee, "rawPassword123"));

        mockMvc.perform(post("/api/trainees/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("Alice.Smith"))
                .andExpect(jsonPath("$.password").value("pass123456"));
    }

    @Test
    @DisplayName("POST /register: blank first name returns 400")
    void register_blankFirstName_returns400() throws Exception {
        TraineeRegistrationRequest req = new TraineeRegistrationRequest();
        req.setFirstName("");
        req.setLastName("Smith");

        mockMvc.perform(post("/api/trainees/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /register: user already a trainer returns 409")
    void register_alreadyTrainer_returns409() throws Exception {
        TraineeRegistrationRequest req = new TraineeRegistrationRequest();
        req.setFirstName("Alice");
        req.setLastName("Smith");

        User existingUser = User.builder().username("Alice.Smith")
                .trainer(Trainer.builder().build()).build();
        when(userRepository.findByUsername("Alice.Smith")).thenReturn(Optional.of(existingUser));

        mockMvc.perform(post("/api/trainees/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }

    // ------------------------------------------------------------------ //
    //  GET /api/trainees/{username}
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("GET /{username}: valid credentials returns profile")
    void getProfile_success() throws Exception {
        trainee.setTrainers(List.of());
        when(facade.getTraineeProfile("Alice.Smith", "pass123456"))
                .thenReturn(Optional.of(trainee));

        mockMvc.perform(get("/api/trainees/Alice.Smith")
                        .header("Authorization", "pass123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    @DisplayName("GET /{username}: unknown trainee returns 404")
    void getProfile_notFound_returns404() throws Exception {
        when(facade.getTraineeProfile("ghost", "pass")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/trainees/ghost")
                        .header("Authorization", "pass"))
                .andExpect(status().isNotFound());
    }

    // ------------------------------------------------------------------ //
    //  PUT /api/trainees
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("PUT /: valid update request returns updated profile")
    void updateProfile_success() throws Exception {
        UpdateTraineeRequest req = new UpdateTraineeRequest();
        req.setUsername("Alice.Smith");
        req.setPassword("pass123456");
        req.setFirstName("Alicia");
        req.setLastName("Smith");
        req.setIsActive(true);

        trainee.setTrainers(List.of());
        when(facade.updateTrainee(eq("Alice.Smith"), eq("pass123456"),
                eq("Alicia"), eq("Smith"), isNull(), isNull(), eq(true)))
                .thenReturn(trainee);

        mockMvc.perform(put("/api/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Alice.Smith"));
    }

    @Test
    @DisplayName("PUT /: missing required fields returns 400")
    void updateProfile_missingFields_returns400() throws Exception {
        UpdateTraineeRequest req = new UpdateTraineeRequest();
        req.setUsername("Alice.Smith");
        // firstName, lastName, isActive missing

        mockMvc.perform(put("/api/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    // ------------------------------------------------------------------ //
    //  DELETE /api/trainees/{username}
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("DELETE /{username}: valid credentials returns 200")
    void deleteProfile_success() throws Exception {
        doNothing().when(facade).deleteTrainee("Alice.Smith", "pass123456");

        mockMvc.perform(delete("/api/trainees/Alice.Smith")
                        .header("Authorization", "pass123456"))
                .andExpect(status().isOk());

        verify(facade).deleteTrainee("Alice.Smith", "pass123456");
    }

    @Test
    @DisplayName("DELETE /{username}: invalid credentials returns 401")
    void deleteProfile_badCredentials_returns401() throws Exception {
        doThrow(new SecurityException("Invalid credentials"))
                .when(facade).deleteTrainee("Alice.Smith", "wrong");

        mockMvc.perform(delete("/api/trainees/Alice.Smith")
                        .header("Authorization", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    // ------------------------------------------------------------------ //
    //  PATCH /api/trainees/activate
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("PATCH /activate: valid request returns 200")
    void activateDeactivate_success() throws Exception {
        String body = """
                {"username":"Alice.Smith","password":"pass123456","isActive":false}
                """;

        doNothing().when(facade).toggleTraineeActive("Alice.Smith", "pass123456");

        mockMvc.perform(patch("/api/trainees/activate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }
}