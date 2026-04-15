package edu.classproject.user;

/**
 * Thrown when a user look-up by userId or email finds no matching record.
 */
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String message) {
        super(message);
    }
}
