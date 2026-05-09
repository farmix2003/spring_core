package farmix.com.spring_core.utils;

import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class UsernameGenerator {

    public String generateUsername(String firstName, String lastName, Set<String> existingUsernames) {
        String base = firstName + "." + lastName;

        if (existingUsernames.contains(base)) {
            return base;
        }
        int count = 1;
        while (existingUsernames.contains(base+count)) {
            base = base.substring(0, base.length() - 1);
            count++;
        }
        return base+count;
    }


}
