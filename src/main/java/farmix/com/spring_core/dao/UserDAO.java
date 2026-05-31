package farmix.com.spring_core.dao;

import farmix.com.spring_core.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class UserDAO {

    private final SessionFactory sessionFactory;

    public User save(User user) {
        sessionFactory.getCurrentSession().persist(user);
        log.debug("Saved user username={}", user.getUsername());
        return user;
    }

    public Optional<User> findByUsername(String username) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM User u WHERE u.username = :username", User.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    public boolean existsByUsername(String username) {
        Long count = sessionFactory.getCurrentSession()
                .createQuery("SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class)
                .setParameter("username", username)
                .uniqueResult();
        return count != null && count > 0;
    }

    /**
     * Returns all usernames that exactly match base OR start with base
     * (e.g. "John.Doe", "John.Doe1", "John.Doe2") — used for serial collision resolution.
     */
    public List<String> findUsernamesByBasePattern(String base, String pattern) {
        return sessionFactory.getCurrentSession()
                .createQuery(
                        "SELECT u.username FROM User u WHERE u.username = :base OR u.username LIKE :pattern",
                        String.class)
                .setParameter("base", base)
                .setParameter("pattern", pattern)
                .list();
    }
}