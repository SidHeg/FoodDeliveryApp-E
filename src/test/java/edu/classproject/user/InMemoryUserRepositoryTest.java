package edu.classproject.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link InMemoryUserRepository}.
 */
class InMemoryUserRepositoryTest {

    private InMemoryUserRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
    }

    @Test
    @DisplayName("save and findById round-trip")
    void saveAndFindById() {
        User user = new User("USR-1", "Alice", "alice@test.com", UserRole.CUSTOMER);
        repository.save(user);

        Optional<User> result = repository.findById("USR-1");
        assertTrue(result.isPresent());
        assertEquals("Alice", result.get().name());
    }

    @Test
    @DisplayName("findById returns empty for unknown id")
    void findByIdUnknown() {
        assertTrue(repository.findById("USR-999").isEmpty());
    }

    @Test
    @DisplayName("findByEmail is case-insensitive")
    void findByEmailCaseInsensitive() {
        repository.save(new User("USR-1", "Alice", "Alice@Example.COM", UserRole.CUSTOMER));

        Optional<User> result = repository.findByEmail("alice@example.com");
        assertTrue(result.isPresent());
        assertEquals("USR-1", result.get().userId());
    }

    @Test
    @DisplayName("findByEmail returns empty when no match")
    void findByEmailNoMatch() {
        assertTrue(repository.findByEmail("nobody@nowhere.com").isEmpty());
    }

    @Test
    @DisplayName("findAll returns all saved users")
    void findAll() {
        repository.save(new User("USR-1", "A", "a@test.com", UserRole.CUSTOMER));
        repository.save(new User("USR-2", "B", "b@test.com", UserRole.DRIVER));

        List<User> all = repository.findAll();
        assertEquals(2, all.size());
    }

    @Test
    @DisplayName("save overwrites user with same id")
    void saveOverwrites() {
        repository.save(new User("USR-1", "Alice", "alice@test.com", UserRole.CUSTOMER));
        repository.save(new User("USR-1", "Alice Updated", "alice@test.com", UserRole.CUSTOMER));

        User fetched = repository.findById("USR-1").orElseThrow();
        assertEquals("Alice Updated", fetched.name());
        assertEquals(1, repository.findAll().size());
    }
}
