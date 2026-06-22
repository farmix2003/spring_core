package farmix.com.spring_core.service;

import farmix.com.spring_core.dao.TrainerDAO;
import farmix.com.spring_core.dao.TrainingTypeDAO;
import farmix.com.spring_core.dao.UserDAO;
import farmix.com.spring_core.exception.ConflictException;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.TrainingType;
import farmix.com.spring_core.model.User;
import farmix.com.spring_core.utils.PasswordGenerator;
import farmix.com.spring_core.utils.UsernameGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerService {

    private final TrainerDAO trainerDAO;
    private final TrainingTypeDAO trainingTypeDAO;
    private final UserDAO userDAO;
    private final PasswordGenerator generator;
    private final UsernameGenerator usernameGenerator;
    private final PasswordEncoder passwordEncoder;

    /**
     * Returns the raw (plaintext) generated password — this is the ONLY
     * place the plaintext is ever available, so it can be returned once
     * to the caller (REST response). Only the bcrypt hash is persisted.
     */
    public record TrainerCreationResult(Trainer trainer, String rawPassword) {}

    @Transactional
    public TrainerCreationResult createTrainer(String firstName, String lastName, Long specializationId) {
        log.info("Creating trainer: {} {}", firstName, lastName);
        validateNotBlank(firstName, "First name");
        validateNotBlank(lastName,  "Last name");
        validateNotAlreadyTrainee(firstName, lastName);

        TrainingType specialization = null;
        if (specializationId != null) {
            specialization = trainingTypeDAO.findById(specializationId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "TrainingType not found: " + specializationId));
        }

        String username     = usernameGenerator.generateUniqueUsername(firstName, lastName);
        String rawPassword   = generator.generatePassword();
        String hashedPassword = passwordEncoder.encode(rawPassword);

        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .username(username)
                .password(hashedPassword)
                .isActive(true)
                .build();

        Trainer trainer = Trainer.builder()
                .user(user)
                .specialization(specialization)
                .build();

        user.setTrainer(trainer);
        userDAO.save(user);
        Trainer saved = trainerDAO.save(trainer);
        log.info("Trainer created: username={}", username);

        return new TrainerCreationResult(saved, rawPassword);
    }

    @Transactional(readOnly = true)
    public boolean authenticate(String username, String rawPassword) {
        log.debug("Authenticating trainer username={}", username);
        return trainerDAO.findByUsername(username)
                .map(t -> passwordEncoder.matches(rawPassword, t.getUser().getPassword()))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public Optional<Trainer> findByUsername(String username) {
        return trainerDAO.findByUsername(username);
    }

    @Transactional
    public void changePassword(String username, String oldRawPassword, String newRawPassword) {
        log.info("Changing password for trainer: username={}", username);
        validateNotBlank(newRawPassword, "New password");

        Trainer trainer = authenticateOrThrow(username, oldRawPassword);
        trainer.getUser().setPassword(passwordEncoder.encode(newRawPassword));
        log.info("Password updated for trainer: username={}", username);
    }

    @Transactional
    public Trainer updateTrainer(String username, String password,
                                 String newFirstName, String newLastName,
                                 Long newSpecializationId, Boolean isActive) {
        Trainer trainer = authenticateOrThrow(username, password);

        if (newFirstName != null && !newFirstName.isBlank()) trainer.getUser().setFirstName(newFirstName);
        if (newLastName  != null && !newLastName.isBlank())  trainer.getUser().setLastName(newLastName);
        if (isActive     != null)                             trainer.getUser().setIsActive(isActive);
        if (newSpecializationId != null) {
            TrainingType spec = trainingTypeDAO.findById(newSpecializationId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "TrainingType not found: " + newSpecializationId));
            trainer.setSpecialization(spec);
        }
        return trainer;
    }

    @Transactional
    public void toggleActive(String username, String password) {
        Trainer trainer = authenticateOrThrow(username, password);
        boolean current = trainer.getUser().getIsActive();
        trainer.getUser().setIsActive(!current);
        log.info("Trainer username={} isActive: {} -> {}", username, current, !current);
    }

    @Transactional(readOnly = true)
    public Trainer authenticateOrThrow(String username, String password) {
        Trainer trainer = trainerDAO.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found: " + username));
        if (!passwordEncoder.matches(password, trainer.getUser().getPassword())) {
            throw new SecurityException("Invalid credentials for trainer: " + username);
        }
        return trainer;
    }

    private void validateNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }

    private void validateNotAlreadyTrainee(String firstName, String lastName) {
        String base = firstName.trim() + "." + lastName.trim();
        userDAO.findByUsername(base).ifPresent(u -> {
            if (u.getTrainee() != null) {
                throw new ConflictException("User is already registered as a trainee: " + base);
            }
        });
    }
}
