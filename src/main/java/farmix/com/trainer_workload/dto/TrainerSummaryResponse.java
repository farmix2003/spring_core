package farmix.com.trainer_workload.dto;

import java.util.List;

public record TrainerSummaryResponse(
        String trainerUsername,
        String trainerFirstName,
        String trainerLastName,
        Boolean trainerStatus,
        List<YearSummary> years) {

    public record YearSummary(Integer year, List<MonthSummary> months) {
    }

    public record MonthSummary(Integer month, Integer trainingSummaryDuration) {
    }
}
