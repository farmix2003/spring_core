package farmix.com.spring_core.req_dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class UpdateTraineeTrainersRequest {

    @NotBlank(message = "Trainee username is required")
    private String traineeUsername;

    @NotBlank(message = "Password is required")
    private String password;

    @NotEmpty(message = "Trainers list must not be empty")
    private List<String> trainerUsernames;
}