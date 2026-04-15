package edu.classproject.user;

import edu.classproject.common.IdGenerator;

import java.util.List;
import java.util.Objects;

/**
 * Default business-logic implementation of {@link UserService}.
 * <p>Enforces:
 * <ul>
 *   <li>Non-null / non-blank name and email</li>
 *   <li>Unique email across all users (case-insensitive)</li>
 * </ul>
 */
public class DefaultUserService implements UserService {
    private final UserRepository userRepository;

    public DefaultUserService(UserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository);
    }

    // ── core registration ──────────────────────────────────────────

    @Override
    public User registerUser(String name, String email, UserRole role) {
        validateInputs(name, email, role);

        // Duplicate-email guard (case-insensitive)
        userRepository.findByEmail(email).ifPresent(existing -> {
            throw new DuplicateEmailException("Email already registered: " + email);
        });

        User user = new User(IdGenerator.nextId("USR"), name.trim(), email.trim().toLowerCase(), role);
        userRepository.save(user);
        return user;
    }

    // ── convenience shortcuts ──────────────────────────────────────

    @Override
    public User registerCustomer(String name, String email) {
        return registerUser(name, email, UserRole.CUSTOMER);
    }

    @Override
    public User registerRestaurantOwner(String name, String email) {
        return registerUser(name, email, UserRole.RESTAURANT_OWNER);
    }

    @Override
    public User registerDriver(String name, String email) {
        return registerUser(name, email, UserRole.DRIVER);
    }

    // ── lookups ────────────────────────────────────────────────────

    @Override
    public User getUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));
    }

    @Override
    public User getUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email must not be null or blank");
        }
        return userRepository.findByEmail(email.trim())
                .orElseThrow(() -> new UserNotFoundException("No user with email: " + email));
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ── internal helpers ───────────────────────────────────────────

    private void validateInputs(String name, String email, UserRole role) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be null or blank");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email must not be null or blank");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role must not be null");
        }
    }
}
