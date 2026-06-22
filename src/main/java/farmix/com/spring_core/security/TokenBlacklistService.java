package farmix.com.spring_core.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class TokenBlacklistService {

    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();

    public void blacklist(String token) {
        blacklistedTokens.add(token);
        log.info("Token blacklisted (logout). Active blacklist size={}", blacklistedTokens.size());
    }

    public boolean isBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }

}
