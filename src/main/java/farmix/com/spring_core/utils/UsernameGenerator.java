package farmix.com.spring_core.utils;

import farmix.com.spring_core.dao.UserDAO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class UsernameGenerator {

    private final UserDAO userDAO;

    public String generateUniqueUsername(String firstName, String lastName) {
        String base = firstName.trim() + "." + lastName.trim();

        List<String> existing = userDAO.findUsernamesByBasePattern(base, base + "%");

        if(existing.isEmpty()) {
            log.debug("Generated unique username: {}", base);
            return base;
        }
        int serial = 1;
        String candidate;

        do {
            candidate = base + serial++;
        }while (existing.contains(candidate));
        log.debug("Generated unique username: {}", candidate);
        return candidate;
    }

}
