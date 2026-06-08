package farmix.com.spring_core.req_dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangeLoginRequest {

    @NotBlank(message = "Username is required")
    private String username;
    @NotBlank(message = "Old password is required")
    private String oldPassword;
    @NotBlank(message = "New password is required")
    private String newPassword;


}
