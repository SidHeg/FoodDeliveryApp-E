package edu.classproject.user;

import java.util.List;

/**
 * Service interface for user registration and look-ups.
 * <p>Supports registering users with different {@link UserRole}s
 * and enforces business rules such as duplicate-email prevention.</p>
 */
public interface UserService {

    /**
     * Register a new user with the given role.
     *
     * @throws DuplicateEmailException if the email is already taken
     * @throws IllegalArgumentException if any argument is null or blank
     */
    User registerUser(String name, String email, UserRole role);

    /** Convenience shorthand — registers a CUSTOMER. */
    User registerCustomer(String name, String email);

    /** Convenience shorthand — registers a RESTAURANT_OWNER. */
    User registerRestaurantOwner(String name, String email);

    /** Convenience shorthand — registers a DRIVER. */
    User registerDriver(String name, String email);

    /**
     * Retrieve a user by id.
     *
     * @throws UserNotFoundException if no user exists with that id
     */
    User getUser(String userId);

    /**
     * Retrieve a user by email (case-insensitive).
     *
     * @throws UserNotFoundException if no user exists with that email
     */
    User getUserByEmail(String email);

    /** Return all registered users. */
    List<User> getAllUsers();
}
