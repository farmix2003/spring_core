package farmix.com.spring_core.service;

import farmix.com.spring_core.dao.TrainerDAO;
import farmix.com.spring_core.dao.TrainingTypeDAO;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.TrainingType;
import farmix.com.spring_core.model.User;
import farmix.com.spring_core.utils.PasswordGenerator;
import farmix.com.spring_core.utils.UsernameGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerService {

    private final TrainerDAO trainerRepository;
    private final TrainingTypeDAO trainingTypeRepository;
    private final UsernameGenerator generator;
    private final PasswordGenerator passwordGenerator;

    // ------------------------------------------------------------------ //
    //  1. Create Trainer profile
    //  Transaction needed: reads existing usernames + writes User + Trainer
    // ------------------------------------------------------------------ //
    @Transactional
    public Trainer createTrainer(String firstName, String lastName, Long specializationId) {
        log.info("Creating trainer: {} {}", firstName, lastName);
        validateNotBlank(firstName, "First name");
        validateNotBlank(lastName,  "Last name");

        TrainingType specialization = null;
        if (specializationId != null) {
            specialization = trainingTypeRepository.findById(specializationId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "TrainingType not found: " + specializationId));
        }
         List<Trainer> allTrainers = trainerRepository.findAll();
         Set<String> set = allTrainers.stream()
                .map(t -> t.getUser().getUsername())
                .collect(Collectors.toSet());
        String username = generator.generateUniqueUsername(firstName, lastName);
        String password = passwordGenerator.generatePassword();

        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .username(username)
                .password(password)
                .isActive(true)
                .build();

        Trainer trainer = Trainer.builder()
                .user(user)
                .specialization(specialization)
                .build();

        user.setTrainer(trainer);
        Trainer saved = trainerRepository.save(trainer);
        log.info("Trainer created: username={}", username);
        return saved;
    }

    // ------------------------------------------------------------------ //
    //  4. Trainer username and password matching
    //  Read-only transaction: just a SELECT
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public boolean authenticate(String username, String password) {
        log.debug("Authenticating trainer username={}", username);
        return trainerRepository.findByUsername(username)
                .map(t -> t.getUser().getPassword().equals(password))
                .orElse(false);
    }

    // ------------------------------------------------------------------ //
    //  5. Select Trainer profile by username
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public Optional<Trainer> findByUsername(String username) {
        log.debug("Fetching trainer: username={}", username);
        return trainerRepository.findByUsername(username);
    }

    // ------------------------------------------------------------------ //
    //  8. Trainer password change
    //  Transaction: read + write in one unit
    // ------------------------------------------------------------------ //
    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        log.info("Changing password for trainer: username={}", username);
        validateNotBlank(newPassword, "New password");
        Trainer trainer = authenticateOrThrow(username, oldPassword);
        trainer.getUser().setPassword(newPassword);
        // dirty-checking: Hibernate detects the change and issues UPDATE on commit
        log.info("Password updated for trainer: username={}", username);
    }

    // ------------------------------------------------------------------ //
    //  9. Update trainer profile
    // ------------------------------------------------------------------ //
    @Transactional
    public Trainer updateTrainer(String username, String password,
                                 String newFirstName, String newLastName,
                                 Long newSpecializationId, Boolean isActive) {
        log.info("Updating trainer profile: username={}", username);
        Trainer trainer = authenticateOrThrow(username, password);

        if (newFirstName != null && !newFirstName.isBlank())
            trainer.getUser().setFirstName(newFirstName);
        if (newLastName != null && !newLastName.isBlank())
            trainer.getUser().setLastName(newLastName);
        if (isActive != null)
            trainer.getUser().setIsActive(isActive);
        if (newSpecializationId != null) {
            TrainingType spec = trainingTypeRepository.findById(newSpecializationId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "TrainingType not found: " + newSpecializationId));
            trainer.setSpecialization(spec);
        }
        // dirty-checking handles the UPDATE
        log.info("Trainer profile updated: username={}", username);
        return trainer;
    }

    // ------------------------------------------------------------------ //
    //  12. Activate / De-activate trainer  — NOT idempotent (toggles)
    // ------------------------------------------------------------------ //
    @Transactional
    public void toggleActive(String username, String password) {
        log.info("Toggling active for trainer: username={}", username);
        Trainer trainer = authenticateOrThrow(username, password);
        boolean current = trainer.getUser().getIsActive();
        trainer.getUser().setIsActive(!current);
        log.info("Trainer username={} isActive: {} -> {}", username, current, !current);
    }

    // ------------------------------------------------------------------ //
    //  Internal helper — used by other services that need trainer auth
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public Trainer authenticateOrThrow(String username, String password) {
        Trainer trainer = trainerRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Trainer not found: " + username));
        if (!trainer.getUser().getPassword().equals(password)) {
            throw new SecurityException("Invalid credentials for trainer: " + username);
        }
        return trainer;
    }

    // ------------------------------------------------------------------ //
    //  Validation helper
    // ------------------------------------------------------------------ //
    private void validateNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}