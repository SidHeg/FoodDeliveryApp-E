package edu.classproject.user;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction for {@link User} persistence.
 * Implementations may be in-memory, JDBC-backed, etc.
 */
public interface UserRepository {

    /** Persist (insert or update) the given user. */
    void save(User user);

    /** Find a user by their unique userId. */
    Optional<User> findById(String userId);

    /** Find a user by their unique email address (case-insensitive). */
    Optional<User> findByEmail(String email);

    /** Return all registered users. */
    List<User> findAll();
}
