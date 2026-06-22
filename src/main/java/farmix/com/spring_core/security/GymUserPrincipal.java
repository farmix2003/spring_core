package farmix.com.spring_core.security;

import farmix.com.spring_core.model.User;
import lombok.Getter;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class GymUserPrincipal implements UserDetails {

    @Getter
    private final User user;
    private final String role;

    public GymUserPrincipal(User user) {
        this.user = user;
        if (user.getTrainer() != null) {
            this.role = "ROLE_TRAINER";
        } else if (user.getTrainee() != null) {
            this.role = "ROLE_TRAINEE";
        } else {
            this.role = "ROLE_NONE";
        }
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public @Nullable String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(user.getIsActive());
    }
}
