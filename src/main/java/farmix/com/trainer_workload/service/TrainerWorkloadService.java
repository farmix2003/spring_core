package farmix.com.trainer_workload.service;

import farmix.com.trainer_workload.dto.TrainerSummaryResponse;
import farmix.com.trainer_workload.dto.TrainerWorkloadAction;
import farmix.com.trainer_workload.dto.TrainerWorkloadRequest;
import farmix.com.trainer_workload.model.TrainerTrainingSummary;
import farmix.com.trainer_workload.repository.TrainerTrainingSummaryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerWorkloadService {

    private final TrainerTrainingSummaryRepository repository;

    public void apply(TrainerWorkloadRequest request) {
        log.info("Processing trainer workload event: trainer={}, action={}, date={}, duration={}",
                request.trainerUsername(), request.actionType(), request.trainingDate(), request.trainingDuration());

        TrainerTrainingSummary summary = repository.findByTrainerUsername(request.trainerUsername())
                .orElseGet(() -> createSummary(request));

        summary.setTrainerFirstName(request.trainerFirstName());
        summary.setTrainerLastName(request.trainerLastName());
        summary.setTrainerStatus(request.isActive());

        applyDuration(summary, request);
        repository.save(summary);

        log.info("Trainer workload document saved: trainer={}, year={}, month={}",
                request.trainerUsername(), request.trainingDate().getYear(), request.trainingDate().getMonthValue());
    }

    public TrainerSummaryResponse getSummary(String trainerUsername, Integer year, Integer month) {
        return repository.findByTrainerUsername(trainerUsername)
                .map(summary -> toResponse(summary, year, month))
                .orElseGet(() -> new TrainerSummaryResponse(trainerUsername, null, null, null, List.of()));
    }

    private TrainerTrainingSummary createSummary(TrainerWorkloadRequest request) {
        log.info("Creating trainer workload document: trainer={}", request.trainerUsername());
        return TrainerTrainingSummary.builder()
                .trainerUsername(request.trainerUsername())
                .trainerFirstName(request.trainerFirstName())
                .trainerLastName(request.trainerLastName())
                .trainerStatus(request.isActive())
                .build();
    }

    private void applyDuration(TrainerTrainingSummary summary, TrainerWorkloadRequest request) {
        int yearValue = request.trainingDate().getYear();
        int monthValue = request.trainingDate().getMonthValue();

        TrainerTrainingSummary.YearSummary year = summary.getYears().stream()
                .filter(item -> item.getYear().equals(yearValue))
                .findFirst()
                .orElseGet(() -> addYear(summary, yearValue));

        TrainerTrainingSummary.MonthSummary month = year.getMonths().stream()
                .filter(item -> item.getMonth().equals(monthValue))
                .findFirst()
                .orElseGet(() -> addMonth(year, monthValue));

        int signedDuration = request.actionType() == TrainerWorkloadAction.ADD
                ? request.trainingDuration()
                : -request.trainingDuration();
        int newDuration = Math.max(0, month.getTrainingSummaryDuration() + signedDuration);
        month.setTrainingSummaryDuration(newDuration);

        if (newDuration == 0 && request.actionType() == TrainerWorkloadAction.DELETE) {
            year.getMonths().remove(month);
        }
        if (year.getMonths().isEmpty()) {
            summary.getYears().remove(year);
        }
    }

    private TrainerTrainingSummary.YearSummary addYear(TrainerTrainingSummary summary, int yearValue) {
        TrainerTrainingSummary.YearSummary year = TrainerTrainingSummary.YearSummary.builder()
                .year(yearValue)
                .build();
        summary.getYears().add(year);
        return year;
    }

    private TrainerTrainingSummary.MonthSummary addMonth(TrainerTrainingSummary.YearSummary year, int monthValue) {
        TrainerTrainingSummary.MonthSummary month = TrainerTrainingSummary.MonthSummary.builder()
                .month(monthValue)
                .trainingSummaryDuration(0)
                .build();
        year.getMonths().add(month);
        return month;
    }

    private TrainerSummaryResponse toResponse(TrainerTrainingSummary summary, Integer year, Integer month) {
        List<TrainerSummaryResponse.YearSummary> years = summary.getYears().stream()
                .filter(item -> year == null || item.getYear().equals(year))
                .sorted(Comparator.comparing(TrainerTrainingSummary.YearSummary::getYear))
                .map(item -> new TrainerSummaryResponse.YearSummary(
                        item.getYear(),
                        item.getMonths().stream()
                                .filter(monthItem -> month == null || monthItem.getMonth().equals(month))
                                .sorted(Comparator.comparing(TrainerTrainingSummary.MonthSummary::getMonth))
                                .map(monthItem -> new TrainerSummaryResponse.MonthSummary(
                                        monthItem.getMonth(),
                                        monthItem.getTrainingSummaryDuration()))
                                .toList()))
                .filter(item -> !item.months().isEmpty())
                .toList();

        return new TrainerSummaryResponse(
                summary.getTrainerUsername(),
                summary.getTrainerFirstName(),
                summary.getTrainerLastName(),
                summary.getTrainerStatus(),
                new ArrayList<>(years));
    }
}
