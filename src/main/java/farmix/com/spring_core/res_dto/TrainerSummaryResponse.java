package farmix.com.spring_core.res_dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TrainerSummaryResponse {

    private String username;
    private String firstName;
    private String lastName;
    private String specialization;

}
