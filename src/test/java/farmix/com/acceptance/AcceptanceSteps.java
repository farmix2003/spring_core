package farmix.com.acceptance;

import farmix.com.spring_core.controller.TestController;
import farmix.com.spring_core.integration.workload.TrainerWorkloadAction;
import farmix.com.spring_core.integration.workload.TrainerWorkloadClient;
import farmix.com.spring_core.integration.workload.TrainerWorkloadEvent;
import farmix.com.spring_core.integration.workload.TrainerWorkloadEventListener;
import farmix.com.spring_core.integration.workload.TrainerWorkloadRequest;
import farmix.com.trainer_workload.controller.TrainerWorkloadController;
import farmix.com.trainer_workload.dto.TrainerSummaryResponse;
import farmix.com.trainer_workload.model.TrainerTrainingSummary;
import farmix.com.trainer_workload.repository.TrainerTrainingSummaryRepository;
import farmix.com.trainer_workload.service.TrainerWorkloadListener;
import farmix.com.trainer_workload.service.TrainerWorkloadService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Assertions;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

public class AcceptanceSteps {

    private MockMvc mockMvc;
    private MvcResult result;
    private TrainerTrainingSummaryRepository repository;
    private TrainerTrainingSummary savedSummary;

    @Given("the main service test API is available")
    public void mainServiceTestApiIsAvailable() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TestController()).build();
    }

    @When("I request the main service greeting")
    public void requestMainServiceGreeting() throws Exception {
        result = mockMvc.perform(get("/api/test/hello")).andReturn();
    }

    @Then("the main service returns the greeting")
    public void mainServiceReturnsGreeting() throws Exception {
        mockMvc.perform(get("/api/test/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello from test endpoint!"));
    }

    @When("I submit an empty echo request")
    public void submitEmptyEchoRequest() throws Exception {
        result = mockMvc.perform(post("/api/test/echo").contentType(MediaType.TEXT_PLAIN)).andReturn();
    }

    @Then("the main service rejects the missing request body")
    public void mainServiceRejectsMissingRequestBody() {
        Assertions.assertEquals(400, result.getResponse().getStatus());
    }

    @Given("the workload service has no summary for {string}")
    public void workloadServiceHasNoSummary(String username) {
        TrainerWorkloadService service = mock(TrainerWorkloadService.class);
        when(service.getSummary(username, null, null))
                .thenReturn(new TrainerSummaryResponse(username, null, null, null, java.util.List.of()));
        mockMvc = MockMvcBuilders.standaloneSetup(new TrainerWorkloadController(service)).build();
    }

    @When("I request the workload summary for {string}")
    public void requestWorkloadSummary(String username) throws Exception {
        result = mockMvc.perform(get("/api/trainer-workloads/{username}", username)).andReturn();
    }

    @Then("the workload service returns an empty summary for {string}")
    public void workloadServiceReturnsEmptySummary(String username) throws Exception {
        Assertions.assertEquals(200, result.getResponse().getStatus());
        Assertions.assertTrue(result.getResponse().getContentAsString().contains("\"trainerUsername\":\"" + username + "\""));
        Assertions.assertTrue(result.getResponse().getContentAsString().contains("\"years\":[]"));
    }

    @Given("a valid training workload event for {string} with duration {int}")
    public void validTrainingWorkloadEvent(String username, int duration) {
        repository = mock(TrainerTrainingSummaryRepository.class);
        when(repository.findByTrainerUsername(username)).thenReturn(Optional.empty());

        JmsTemplate jmsTemplate = mock(JmsTemplate.class);
        TrainerWorkloadClient client = new TrainerWorkloadClient(jmsTemplate);
        ReflectionTestUtils.setField(client, "queue", "trainer.workload.queue");
        TrainerWorkloadEventListener eventListener = new TrainerWorkloadEventListener(client);
        eventListener.sendAfterCommit(new TrainerWorkloadEvent(new TrainerWorkloadRequest(
                username, "John", "Doe", true, LocalDate.of(2026, 7, 10), duration, TrainerWorkloadAction.ADD)));

        ArgumentCaptor<TrainerWorkloadRequest> message = ArgumentCaptor.forClass(TrainerWorkloadRequest.class);
        verify(jmsTemplate).convertAndSend(eq("trainer.workload.queue"), message.capture());
        TrainerWorkloadRequest sent = message.getValue();

        TrainerWorkloadListener listener = new TrainerWorkloadListener(
                new TrainerWorkloadService(repository),
                Validation.buildDefaultValidatorFactory().getValidator());
        listener.receiveMessage(new farmix.com.trainer_workload.dto.TrainerWorkloadRequest(
                sent.trainerUsername(), sent.trainerFirstName(), sent.trainerLastName(), sent.isActive(),
                sent.trainingDate(), sent.trainingDuration(),
                farmix.com.trainer_workload.dto.TrainerWorkloadAction.valueOf(sent.actionType().name())));
    }

    @When("the workload service consumes the event")
    public void workloadServiceConsumesEvent() {
        ArgumentCaptor<TrainerTrainingSummary> summary = ArgumentCaptor.forClass(TrainerTrainingSummary.class);
        verify(repository).save(summary.capture());
        savedSummary = summary.getValue();
    }

    @Then("the workload summary contains {int} minutes in July {int}")
    public void workloadSummaryContainsMinutes(int duration, int year) {
        Assertions.assertEquals(year, savedSummary.getYears().get(0).getYear());
        Assertions.assertEquals(7, savedSummary.getYears().get(0).getMonths().get(0).getMonth());
        Assertions.assertEquals(duration,
                savedSummary.getYears().get(0).getMonths().get(0).getTrainingSummaryDuration());
    }
}
