package edu.classproject.user;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Simple in-memory implementation of {@link UserRepository}.
 * Suitable for demos and unit testing; data is lost on JVM shutdown.
 */
public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> storage = new LinkedHashMap<>();

    @Override
    public void save(User user) {
        storage.put(user.userId(), user);
    }

    @Override
    public Optional<User> findById(String userId) {
        return Optional.ofNullable(storage.get(userId));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return storage.values().stream()
                .filter(u -> u.email().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(storage.values());
    }
}
