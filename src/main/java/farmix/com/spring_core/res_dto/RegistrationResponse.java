package farmix.com.spring_core.res_dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegistrationResponse {
    private String username;
    private String password;
    /** Bearer token issued immediately on registration — task requirement #6. */
    private String token;
}