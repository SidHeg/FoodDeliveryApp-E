package edu.classproject.user;

/**
 * Thrown when a registration attempt uses an email that already belongs
 * to another registered user.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String message) {
        super(message);
    }
}
