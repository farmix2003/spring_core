package farmix.com.spring_core.utils;

import farmix.com.spring_core.dao.UserDAO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsernameGeneratorTest {

    @Mock private UserDAO userRepository;

    @InjectMocks private UsernameGenerator generator;

    @Test
    @DisplayName("generateUsername: no collision returns base username")
    void generateUsername_noCollision() {
        when(userRepository.findUsernamesByBasePattern(eq("John.Doe"), anyString()))
                .thenReturn(List.of());

        assertThat(generator.generateUniqueUsername("John", "Doe")).isEqualTo("John.Doe");
    }

    @Test
    @DisplayName("generateUsername: one collision appends '1'")
    void generateUsername_oneCollision() {
        when(userRepository.findUsernamesByBasePattern(eq("John.Doe"), anyString()))
                .thenReturn(List.of("John.Doe"));

        assertThat(generator.generateUniqueUsername("John", "Doe")).isEqualTo("John.Doe1");;
    }

    @Test
    @DisplayName("generateUsername: multiple collisions increments serial correctly")
    void generateUsername_multipleCollisions() {
        when(userRepository.findUsernamesByBasePattern(eq("John.Doe"), anyString()))
                .thenReturn(List.of("John.Doe", "John.Doe1", "John.Doe2"));

        assertThat(generator.generateUniqueUsername("John", "Doe")).isEqualTo("John.Doe3");
    }

    @Test
    @DisplayName("generateUsername: trims surrounding whitespace from name parts")
    void generateUsername_trimsWhitespace() {
        when(userRepository.findUsernamesByBasePattern(eq("Alice.Smith"), anyString()))
                .thenReturn(List.of());

        assertThat(generator.generateUniqueUsername("  Alice  ", "  Smith  ")).isEqualTo("Alice.Smith");
    }
}