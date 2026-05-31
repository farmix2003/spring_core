package farmix.com.spring_core.service;

import farmix.com.spring_core.dao.TraineeDAO;
import farmix.com.spring_core.dao.TrainerDAO;
import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.User;
import farmix.com.spring_core.utils.PasswordGenerator;
import farmix.com.spring_core.utils.UsernameGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TraineeService {

    private final TraineeDAO traineeRepository;
    private final TrainerDAO trainerRepository;
    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;

    // ------------------------------------------------------------------ //
    //  2. Create Trainee profile
    //  Transaction: reads usernames + writes User + Trainee
    // ------------------------------------------------------------------ //
    @Transactional
    public Trainee createTrainee(String firstName, String lastName,
                                 LocalDate dateOfBirth, String address) {
        log.info("Creating trainee: {} {}", firstName, lastName);
         validateNotBlank(firstName, "First name");
         validateNotBlank(lastName,  "Last name");

         String username = usernameGenerator.generateUniqueUsername(firstName, lastName);
        String password = passwordGenerator.generatePassword();

        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .username(username)
                .password(password)
                .isActive(true)
                .build();

        Trainee trainee = Trainee.builder()
                .user(user)
                .dateOfBirth(dateOfBirth)   // optional
                .address(address)           // optional
                .build();

        user.setTrainee(trainee);
        Trainee saved = traineeRepository.save(trainee);
        log.info("Trainee created: username={}", username);
        return saved;
    }

    // ------------------------------------------------------------------ //
    //  3. Trainee username and password matching
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public boolean authenticate(String username, String password) {
        log.debug("Authenticating trainee: username={}", username);
        return traineeRepository.findByUsername(username)
                .map(t -> t.getUser().getPassword().equals(password))
                .orElse(false);
    }

    // ------------------------------------------------------------------ //
    //  6. Select Trainee profile by username
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public Optional<Trainee> findByUsername(String username) {
        log.debug("Fetching trainee: username={}", username);
        return traineeRepository.findByUsername(username);
    }

    // ------------------------------------------------------------------ //
    //  7. Trainee password change
    //  Transaction: read + write; dirty-checking issues the UPDATE
    // ------------------------------------------------------------------ //
    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        log.info("Changing password for trainee: username={}", username);
        validateNotBlank(newPassword, "New password");
        Trainee trainee = authenticateOrThrow(username, oldPassword);
        trainee.getUser().setPassword(newPassword);
        log.info("Password updated for trainee: username={}", username);
    }

    // ------------------------------------------------------------------ //
    //  10. Update trainee profile
    // ------------------------------------------------------------------ //
    @Transactional
    public Trainee updateTrainee(String username, String password,
                                 String newFirstName, String newLastName,
                                 LocalDate newDateOfBirth, String newAddress,
                                 Boolean isActive) {
        log.info("Updating trainee profile: username={}", username);
        Trainee trainee = authenticateOrThrow(username, password);

        if (newFirstName   != null && !newFirstName.isBlank())
            trainee.getUser().setFirstName(newFirstName);
        if (newLastName    != null && !newLastName.isBlank())
            trainee.getUser().setLastName(newLastName);
        if (newDateOfBirth != null) trainee.setDateOfBirth(newDateOfBirth);
        if (newAddress     != null) trainee.setAddress(newAddress);
        if (isActive       != null) trainee.getUser().setIsActive(isActive);

        log.info("Trainee profile updated: username={}", username);
        return trainee;
    }

    // ------------------------------------------------------------------ //
    //  11. Activate / De-activate trainee  — NOT idempotent (toggles)
    // ------------------------------------------------------------------ //
    @Transactional
    public void toggleActive(String username, String password) {
        log.info("Toggling active for trainee: username={}", username);
        Trainee trainee = authenticateOrThrow(username, password);
        boolean current = trainee.getUser().getIsActive();
        trainee.getUser().setIsActive(!current);
        log.info("Trainee username={} isActive: {} -> {}", username, current, !current);
    }

    // ------------------------------------------------------------------ //
    //  13. Delete trainee by username — hard delete, cascades trainings
    //  Transaction: read + delete in one unit; rollback if either fails
    // ------------------------------------------------------------------ //
    @Transactional
    public void deleteByUsername(String username, String password) {
        log.info("Deleting trainee: username={}", username);
        Trainee trainee = authenticateOrThrow(username, password);
        traineeRepository.delete(trainee);
        // orphanRemoval on Trainee.trainings cascades deletes to Training rows
        log.info("Trainee deleted: username={}", username);
    }

    // ------------------------------------------------------------------ //
    //  17. Get trainers not assigned to this trainee
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public List<Trainer> getUnassignedTrainers(String username, String password) {
        log.debug("Fetching unassigned trainers for trainee: username={}", username);
        authenticateOrThrow(username, password);
        return trainerRepository.findNotAssignedToTrainee(username);
    }

    // ------------------------------------------------------------------ //
    //  18. Update Trainee's trainers list
    //  Transaction: reads trainers + updates join table in one unit
    // ------------------------------------------------------------------ //
    @Transactional
    public Trainee updateTrainersList(String username, String password, List<Long> trainerIds) {
        log.info("Updating trainers list for trainee: username={}", username);
        Trainee trainee = authenticateOrThrow(username, password);

        List<Trainer> newTrainers = new ArrayList<>();
        for (Long id : trainerIds) {
            Trainer trainer = trainerRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Trainer not found: " + id));
            newTrainers.add(trainer);
        }
        trainee.setTrainers(newTrainers);
        // dirty-checking updates the trainee_trainer join table on commit
        log.info("Trainers list updated for trainee: username={}, count={}", username, newTrainers.size());
        return trainee;
    }

    // ------------------------------------------------------------------ //
    //  Internal helpers
    // ------------------------------------------------------------------ //
    public Trainee authenticateOrThrow(String username, String password) {
        Trainee trainee = traineeRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Trainee not found: " + username));
        if (!trainee.getUser().getPassword().equals(password)) {
            throw new SecurityException("Invalid credentials for trainee: " + username);
        }
        return trainee;
    }

    private void validateNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}