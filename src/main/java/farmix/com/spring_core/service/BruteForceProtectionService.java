package farmix.com.spring_core.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class BruteForceProtectionService {

    private static final int MAX_ATTEMPTS = 3;
    private static final long LOCK_DURATION_MS = 5*60*1000L;

    private final ConcurrentHashMap<String, AtomicInteger> attemptsByUser = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Instant> lockedUntilByUser = new ConcurrentHashMap<>();

    public void registerFailedAttempt(String username) {
        int attempts = attemptsByUser
                .computeIfAbsent(username, k -> new AtomicInteger(0))
                .incrementAndGet();

        log.warn("Failed login attempt #{} for username={}", attempts, username);

        if (attempts >= MAX_ATTEMPTS) {
            Instant lockUntil = Instant.now().plusMillis(LOCK_DURATION_MS);
            lockedUntilByUser.put(username, lockUntil);
            log.warn("Username={} locked until {} after {} failed attempts", username, lockUntil, attempts);
        }
    }

    public void registerSuccessfulLogin(String username) {
        attemptsByUser.remove(username);
        lockedUntilByUser.remove(username);
        log.debug("Cleared failed-attempt counter for username={}", username);
    }

    public boolean isBlocked(String username) {
        Instant lockUntil = lockedUntilByUser.get(username);
        if (lockUntil == null) {
            return false;
        }
        if (Instant.now().isAfter(lockUntil)) {
            lockedUntilByUser.remove(username);
            attemptsByUser.remove(username);
            log.info("Lock expired for username={}, attempts reset", username);
            return false;
        }
        return true;
    }

    public long getRemainingLockSeconds(String username) {
        Instant lockUntil = lockedUntilByUser.get(username);
        if (lockUntil == null) return 0;
        long remaining = lockUntil.getEpochSecond() - Instant.now().getEpochSecond();
        return Math.max(remaining, 0);
    }

}
