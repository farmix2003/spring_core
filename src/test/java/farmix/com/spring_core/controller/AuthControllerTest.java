package farmix.com.spring_core.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import farmix.com.spring_core.exception.GlobalExceptionHandler;
import farmix.com.spring_core.facade.GymFacade;
import farmix.com.spring_core.req_dto.ChangeLoginRequest;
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

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock private GymFacade facade;

    @InjectMocks private AuthController controller;

    private MockMvc      mockMvc;
    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        mapper = new ObjectMapper();
    }

    // ------------------------------------------------------------------ //
    //  GET /api/auth/login
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("GET /login: valid trainee credentials returns 200")
    void login_validTrainee_returns200() throws Exception {
        when(facade.traineeLogin("Alice.Smith", "pass123456")).thenReturn(true);

        mockMvc.perform(get("/api/auth/login")
                        .param("username", "Alice.Smith")
                        .param("password", "pass123456"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /login: valid trainer credentials returns 200")
    void login_validTrainer_returns200() throws Exception {
        when(facade.traineeLogin("John.Doe", "secret1234")).thenReturn(false);
        when(facade.trainerLogin("John.Doe", "secret1234")).thenReturn(true);

        mockMvc.perform(get("/api/auth/login")
                        .param("username", "John.Doe")
                        .param("password", "secret1234"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /login: invalid credentials returns 401")
    void login_invalidCredentials_returns401() throws Exception {
        when(facade.traineeLogin("Alice.Smith", "wrong")).thenReturn(false);
        when(facade.trainerLogin("Alice.Smith", "wrong")).thenReturn(false);

        mockMvc.perform(get("/api/auth/login")
                        .param("username", "Alice.Smith")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /login: missing username param returns 400")
    void login_missingUsername_returns400() throws Exception {
        mockMvc.perform(get("/api/auth/login")
                        .param("password", "pass123456"))
                .andExpect(status().isBadRequest());
    }

    // ------------------------------------------------------------------ //
    //  PUT /api/auth/change-login
    // ------------------------------------------------------------------ //
    @Test
    @DisplayName("PUT /change-login: valid trainee password change returns 200")
    void changeLogin_trainee_returns200() throws Exception {
        ChangeLoginRequest req = new ChangeLoginRequest();
        req.setUsername("Alice.Smith");
        req.setOldPassword("pass123456");
        req.setNewPassword("newPass999");

        when(facade.traineeLogin("Alice.Smith", "pass123456")).thenReturn(true);
        doNothing().when(facade).changeTraineePassword("Alice.Smith", "pass123456", "newPass999");

        mockMvc.perform(put("/api/auth/change-login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk());

        verify(facade).changeTraineePassword("Alice.Smith", "pass123456", "newPass999");
    }

    @Test
    @DisplayName("PUT /change-login: valid trainer password change returns 200")
    void changeLogin_trainer_returns200() throws Exception {
        ChangeLoginRequest req = new ChangeLoginRequest();
        req.setUsername("John.Doe");
        req.setOldPassword("secret1234");
        req.setNewPassword("newSecret99");

        when(facade.traineeLogin("John.Doe", "secret1234")).thenReturn(false);
        when(facade.trainerLogin("John.Doe", "secret1234")).thenReturn(true);
        doNothing().when(facade).changeTrainerPassword("John.Doe", "secret1234", "newSecret99");

        mockMvc.perform(put("/api/auth/change-login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /change-login: wrong old password returns 401")
    void changeLogin_wrongOldPassword_returns401() throws Exception {
        ChangeLoginRequest req = new ChangeLoginRequest();
        req.setUsername("Alice.Smith");
        req.setOldPassword("wrong");
        req.setNewPassword("newPass");

        when(facade.traineeLogin("Alice.Smith", "wrong")).thenReturn(false);
        when(facade.trainerLogin("Alice.Smith", "wrong")).thenReturn(false);

        mockMvc.perform(put("/api/auth/change-login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("PUT /change-login: blank new password returns 400")
    void changeLogin_blankNewPassword_returns400() throws Exception {
        ChangeLoginRequest req = new ChangeLoginRequest();
        req.setUsername("Alice.Smith");
        req.setOldPassword("pass123456");
        req.setNewPassword("");

        mockMvc.perform(put("/api/auth/change-login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }
}