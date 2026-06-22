package farmix.com.spring_core.service;

import farmix.com.spring_core.dao.TraineeDAO;
import farmix.com.spring_core.dao.TrainerDAO;
import farmix.com.spring_core.dao.UserDAO;
import farmix.com.spring_core.exception.ConflictException;
import farmix.com.spring_core.model.Trainee;
import farmix.com.spring_core.model.Trainer;
import farmix.com.spring_core.model.User;
import farmix.com.spring_core.utils.PasswordGenerator;
import farmix.com.spring_core.utils.UsernameGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TraineeService {

    private final TraineeDAO traineeDAO;
    private final TrainerDAO trainerDAO;
    private final UserDAO userDAO;
    private final PasswordGenerator generator;
    private final UsernameGenerator usernameGenerator;
    private final PasswordEncoder passwordEncoder;

    public record TraineeCreationResult(Trainee trainee, String rawPassword) {}

    @Transactional
    public TraineeCreationResult createTrainee(String firstName, String lastName,
                                               LocalDate dateOfBirth, String address) {
        log.info("Creating trainee: {} {}", firstName, lastName);
        validateNotBlank(firstName, "First name");
        validateNotBlank(lastName,  "Last name");
        validateNotAlreadyTrainer(firstName, lastName);

        String username      = usernameGenerator.generateUniqueUsername(firstName, lastName);
        String rawPassword    = generator.generatePassword();
        String hashedPassword = passwordEncoder.encode(rawPassword);

        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .username(username)
                .password(hashedPassword)
                .isActive(true)
                .build();

        Trainee trainee = Trainee.builder()
                .user(user)
                .dateOfBirth(dateOfBirth)
                .address(address)
                .build();

        user.setTrainee(trainee);
        userDAO.save(user);
        Trainee saved = traineeDAO.save(trainee);
        log.info("Trainee created: username={}", username);

        return new TraineeCreationResult(saved, rawPassword);
    }

    @Transactional(readOnly = true)
    public boolean authenticate(String username, String rawPassword) {
        log.debug("Authenticating trainee username={}", username);
        return traineeDAO.findByUsername(username)
                .map(t -> passwordEncoder.matches(rawPassword, t.getUser().getPassword()))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public Optional<Trainee> findByUsername(String username) {
        return traineeDAO.findByUsername(username);
    }

    @Transactional
    public void changePassword(String username, String oldRawPassword, String newRawPassword) {
        log.info("Changing password for trainee: username={}", username);
        validateNotBlank(newRawPassword, "New password");

        Trainee trainee = authenticateOrThrow(username, oldRawPassword);
        trainee.getUser().setPassword(passwordEncoder.encode(newRawPassword));
        log.info("Password updated for trainee: username={}", username);
    }

    @Transactional
    public Trainee updateTrainee(String username, String password,
                                 String newFirstName, String newLastName,
                                 LocalDate newDateOfBirth, String newAddress,
                                 Boolean isActive) {
        Trainee trainee = authenticateOrThrow(username, password);

        if (newFirstName   != null && !newFirstName.isBlank()) trainee.getUser().setFirstName(newFirstName);
        if (newLastName    != null && !newLastName.isBlank())  trainee.getUser().setLastName(newLastName);
        if (newDateOfBirth != null) trainee.setDateOfBirth(newDateOfBirth);
        if (newAddress     != null) trainee.setAddress(newAddress);
        if (isActive       != null) trainee.getUser().setIsActive(isActive);

        return trainee;
    }

    @Transactional
    public void toggleActive(String username, String password) {
        Trainee trainee = authenticateOrThrow(username, password);
        boolean current = trainee.getUser().getIsActive();
        trainee.getUser().setIsActive(!current);
        log.info("Trainee username={} isActive: {} -> {}", username, current, !current);
    }

    @Transactional
    public void deleteByUsername(String username, String password) {
        Trainee trainee = authenticateOrThrow(username, password);
        traineeDAO.delete(trainee);
        log.info("Trainee deleted: username={}", username);
    }

    @Transactional(readOnly = true)
    public List<Trainer> getUnassignedTrainers(String username, String password) {
        authenticateOrThrow(username, password);
        return trainerDAO.findNotAssignedToTrainee(username);
    }

    @Transactional(readOnly = true)
    public List<Trainer> getUnassignedTrainers(String username) {
        traineeDAO.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Trainee not found: " + username));
        return trainerDAO.findNotAssignedToTrainee(username);
    }

    @Transactional
    public Trainee updateTrainersList(String username, String password, List<Long> trainerIds) {
        Trainee trainee = authenticateOrThrow(username, password);

        List<Trainer> newTrainers = new ArrayList<>();
        for (Long id : trainerIds) {
            Trainer t = trainerDAO.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Trainer not found: " + id));
            newTrainers.add(t);
        }
        trainee.setTrainers(newTrainers);
        return trainee;
    }

    @Transactional(readOnly = true)
    public Trainee authenticateOrThrow(String username, String password) {
        Trainee trainee = traineeDAO.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Trainee not found: " + username));
        if (!passwordEncoder.matches(password, trainee.getUser().getPassword())) {
            throw new SecurityException("Invalid credentials for trainee: " + username);
        }
        return trainee;
    }

    private void validateNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }

    private void validateNotAlreadyTrainer(String firstName, String lastName) {
        String base = firstName.trim() + "." + lastName.trim();
        userDAO.findByUsername(base).ifPresent(u -> {
            if (u.getTrainer() != null) {
                throw new ConflictException("User is already registered as a trainer: " + base);
            }
        });
    }
}
