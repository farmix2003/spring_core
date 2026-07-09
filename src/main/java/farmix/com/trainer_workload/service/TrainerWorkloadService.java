package farmix.com.trainer_workload.service;

import farmix.com.trainer_workload.dto.TrainerSummaryResponse;
import farmix.com.trainer_workload.dto.TrainerWorkloadAction;
import farmix.com.trainer_workload.dto.TrainerWorkloadRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class TrainerWorkloadService {

    private final Map<String, TrainerAccumulator> summaries = new ConcurrentHashMap<>();

    public void apply(TrainerWorkloadRequest request) {
        TrainerAccumulator accumulator = summaries.computeIfAbsent(
                request.trainerUsername(),
                ignored -> new TrainerAccumulator(request.trainerUsername()));

        accumulator.apply(request);
        log.info("Trainer workload applied: trainer={}, action={}, date={}, duration={}",
                request.trainerUsername(), request.actionType(), request.trainingDate(), request.trainingDuration());
    }

    public TrainerSummaryResponse getSummary(String trainerUsername, Integer year, Integer month) {
        TrainerAccumulator accumulator = summaries.get(trainerUsername);
        if (accumulator == null) {
            return new TrainerSummaryResponse(trainerUsername, null, null, null, List.of());
        }
        return accumulator.toResponse(year, month);
    }

    private static final class TrainerAccumulator {
        private final String username;
        private String firstName;
        private String lastName;
        private Boolean isActive;
        private final Map<YearMonth, Integer> durationByMonth = new ConcurrentHashMap<>();

        private TrainerAccumulator(String username) {
            this.username = username;
        }

        private synchronized void apply(TrainerWorkloadRequest request) {
            this.firstName = request.trainerFirstName();
            this.lastName = request.trainerLastName();
            this.isActive = request.isActive();

            YearMonth key = YearMonth.from(request.trainingDate());
            int signedDuration = request.actionType() == TrainerWorkloadAction.ADD
                    ? request.trainingDuration()
                    : -request.trainingDuration();

            durationByMonth.merge(key, signedDuration, Integer::sum);
            if (durationByMonth.getOrDefault(key, 0) <= 0) {
                durationByMonth.remove(key);
            }
        }

        private TrainerSummaryResponse toResponse(Integer year, Integer month) {
            Map<Integer, List<TrainerSummaryResponse.MonthSummary>> monthsByYear = new ConcurrentHashMap<>();

            durationByMonth.entrySet().stream()
                    .filter(entry -> year == null || entry.getKey().getYear() == year)
                    .filter(entry -> month == null || entry.getKey().getMonthValue() == month)
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> monthsByYear
                            .computeIfAbsent(entry.getKey().getYear(), ignored -> new ArrayList<>())
                            .add(new TrainerSummaryResponse.MonthSummary(
                                    entry.getKey().getMonthValue(),
                                    entry.getValue())));

            List<TrainerSummaryResponse.YearSummary> years = monthsByYear.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .map(entry -> new TrainerSummaryResponse.YearSummary(
                            entry.getKey(),
                            entry.getValue().stream()
                                    .sorted(Comparator.comparing(TrainerSummaryResponse.MonthSummary::month))
                                    .toList()))
                    .toList();

            return new TrainerSummaryResponse(username, firstName, lastName, isActive, years);
        }
    }
}
