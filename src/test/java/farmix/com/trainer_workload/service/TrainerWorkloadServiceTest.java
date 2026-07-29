package farmix.com.trainer_workload.service;

import farmix.com.trainer_workload.dto.TrainerSummaryResponse;
import farmix.com.trainer_workload.dto.TrainerWorkloadAction;
import farmix.com.trainer_workload.dto.TrainerWorkloadRequest;
import farmix.com.trainer_workload.model.TrainerTrainingSummary;
import farmix.com.trainer_workload.repository.TrainerTrainingSummaryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerWorkloadServiceTest {

    @Mock
    private TrainerTrainingSummaryRepository repository;

    private TrainerWorkloadService service;

    @BeforeEach
    void setUp() {
        service = new TrainerWorkloadService(repository);
    }

    @Test
    @DisplayName("apply: creates trainer document with year and month when trainer does not exist")
    void apply_createsDocument() {
        when(repository.findByTrainerUsername("John.Doe")).thenReturn(Optional.empty());

        service.apply(request("John.Doe", 2026, 7, 60, TrainerWorkloadAction.ADD));

        ArgumentCaptor<TrainerTrainingSummary> captor = ArgumentCaptor.forClass(TrainerTrainingSummary.class);
        verify(repository).save(captor.capture());

        TrainerTrainingSummary saved = captor.getValue();
        assertThat(saved.getTrainerUsername()).isEqualTo("John.Doe");
        assertThat(saved.getTrainerFirstName()).isEqualTo("John");
        assertThat(saved.getTrainerLastName()).isEqualTo("Doe");
        assertThat(saved.getTrainerStatus()).isTrue();
        assertThat(saved.getYears()).hasSize(1);
        assertThat(saved.getYears().get(0).getYear()).isEqualTo(2026);
        assertThat(saved.getYears().get(0).getMonths()).hasSize(1);
        assertThat(saved.getYears().get(0).getMonths().get(0).getMonth()).isEqualTo(7);
        assertThat(saved.getYears().get(0).getMonths().get(0).getTrainingSummaryDuration()).isEqualTo(60);
    }

    @Test
    @DisplayName("apply: updates existing month duration")
    void apply_updatesExistingMonth() {
        TrainerTrainingSummary existing = summary("John.Doe", 2026, 7, 60);
        when(repository.findByTrainerUsername("John.Doe")).thenReturn(Optional.of(existing));

        service.apply(request("John.Doe", 2026, 7, 45, TrainerWorkloadAction.ADD));

        verify(repository).save(existing);
        assertThat(existing.getYears().get(0).getMonths().get(0).getTrainingSummaryDuration())
                .isEqualTo(105);
    }

    @Test
    @DisplayName("apply: subtracts duration for DELETE and removes zero month")
    void apply_deleteRemovesZeroMonth() {
        TrainerTrainingSummary existing = summary("John.Doe", 2026, 7, 60);
        when(repository.findByTrainerUsername("John.Doe")).thenReturn(Optional.of(existing));

        service.apply(request("John.Doe", 2026, 7, 60, TrainerWorkloadAction.DELETE));

        verify(repository).save(existing);
        assertThat(existing.getYears()).isEmpty();
    }

    @Test
    @DisplayName("getSummary: filters by year and month")
    void getSummary_filtersYearAndMonth() {
        TrainerTrainingSummary existing = summary("John.Doe", 2026, 7, 60);
        existing.getYears().add(year(2026, month(8, 30)));
        existing.getYears().add(year(2027, month(7, 90)));
        when(repository.findByTrainerUsername("John.Doe")).thenReturn(Optional.of(existing));

        TrainerSummaryResponse response = service.getSummary("John.Doe", 2026, 7);

        assertThat(response.trainerUsername()).isEqualTo("John.Doe");
        assertThat(response.years()).hasSize(1);
        assertThat(response.years().get(0).year()).isEqualTo(2026);
        assertThat(response.years().get(0).months()).hasSize(1);
        assertThat(response.years().get(0).months().get(0).month()).isEqualTo(7);
        assertThat(response.years().get(0).months().get(0).trainingSummaryDuration()).isEqualTo(60);
    }

    private TrainerWorkloadRequest request(String username, int year, int month, int duration, TrainerWorkloadAction action) {
        return new TrainerWorkloadRequest(
                username,
                "John",
                "Doe",
                true,
                LocalDate.of(year, month, 10),
                duration,
                action);
    }

    private TrainerTrainingSummary summary(String username, int year, int month, int duration) {
        return TrainerTrainingSummary.builder()
                .trainerUsername(username)
                .trainerFirstName("John")
                .trainerLastName("Doe")
                .trainerStatus(true)
                .years(new ArrayList<>(List.of(year(year, month(month, duration)))))
                .build();
    }

    private TrainerTrainingSummary.YearSummary year(int year, TrainerTrainingSummary.MonthSummary month) {
        return TrainerTrainingSummary.YearSummary.builder()
                .year(year)
                .months(new ArrayList<>(List.of(month)))
                .build();
    }

    private TrainerTrainingSummary.MonthSummary month(int month, int duration) {
        return TrainerTrainingSummary.MonthSummary.builder()
                .month(month)
                .trainingSummaryDuration(duration)
                .build();
    }
}
