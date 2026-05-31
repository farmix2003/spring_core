package farmix.com.spring_core.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ExtendWith(MockitoExtension.class)
public class PasswordGeneratorTest {


    @InjectMocks
    private PasswordGenerator generator;

    @Test
    @DisplayName("generatePassword: returns exactly 10 characters")
    void generatePassword_length() {
        assertThat(generator.generatePassword()).hasSize(10);
    }

    @Test
    @DisplayName("generatePassword: contains only alphanumeric characters")
    void generatePassword_alphanumeric() {
        assertThat(generator.generatePassword()).matches("[A-Za-z0-9]+");
    }

    @Test
    @DisplayName("generatePassword: two consecutive calls produce different values")
    void generatePassword_isRandom() {
        // Probability of collision ≈ 62^-10, negligible
        assertThat(generator.generatePassword()).isNotEqualTo(generator.generatePassword());
    }

}
