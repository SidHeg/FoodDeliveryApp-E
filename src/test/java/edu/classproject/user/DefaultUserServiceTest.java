package edu.classproject.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the User Identity and Roles module.
 *
 * Coverage:
 *  - Happy-path registration for CUSTOMER, RESTAURANT_OWNER, DRIVER
 *  - Duplicate-email validation
 *  - User-not-found by id and by email
 *  - Blank / null input validation
 *  - getAllUsers list behaviour
 */
class DefaultUserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new DefaultUserService(new InMemoryUserRepository());
    }

    // ── Happy-path registration ──────────────────────────────────────────

    @Nested
    @DisplayName("Happy-path registration")
    class Registration {

        @Test
        @DisplayName("Register a CUSTOMER successfully")
        void registerCustomer() {
            User user = userService.registerCustomer("Alice", "alice@example.com");

            assertNotNull(user.userId());
            assertTrue(user.userId().startsWith("USR-"));
            assertEquals("Alice", user.name());
            assertEquals("alice@example.com", user.email());
            assertEquals(UserRole.CUSTOMER, user.role());
        }

        @Test
        @DisplayName("Register a RESTAURANT_OWNER successfully")
        void registerRestaurantOwner() {
            User user = userService.registerRestaurantOwner("Bob", "bob@restaurant.com");

            assertNotNull(user.userId());
            assertEquals(UserRole.RESTAURANT_OWNER, user.role());
            assertEquals("bob@restaurant.com", user.email());
        }

        @Test
        @DisplayName("Register a DRIVER successfully")
        void registerDriver() {
            User user = userService.registerDriver("Charlie", "charlie@drivers.com");

            assertNotNull(user.userId());
            assertEquals(UserRole.DRIVER, user.role());
            assertEquals("charlie@drivers.com", user.email());
        }

        @Test
        @DisplayName("Register user with generic registerUser method")
        void registerUserGeneric() {
            User user = userService.registerUser("Diana", "diana@example.com", UserRole.ADMIN);

            assertEquals(UserRole.ADMIN, user.role());
            assertEquals("diana@example.com", user.email());
        }

        @Test
        @DisplayName("Registered users appear in getAllUsers")
        void getAllUsersReturnsRegistered() {
            userService.registerCustomer("A", "a@test.com");
            userService.registerDriver("B", "b@test.com");

            List<User> all = userService.getAllUsers();
            assertEquals(2, all.size());
        }
    }

    // ── Duplicate email validation ───────────────────────────────────────

    @Nested
    @DisplayName("Duplicate email validation")
    class DuplicateEmail {

        @Test
        @DisplayName("Duplicate email throws DuplicateEmailException")
        void duplicateEmailThrows() {
            userService.registerCustomer("Alice", "alice@example.com");

            DuplicateEmailException ex = assertThrows(
                    DuplicateEmailException.class,
                    () -> userService.registerDriver("Alice2", "alice@example.com")
            );
            assertTrue(ex.getMessage().contains("alice@example.com"));
        }

        @Test
        @DisplayName("Duplicate email check is case-insensitive")
        void duplicateEmailCaseInsensitive() {
            userService.registerCustomer("Alice", "Alice@Example.COM");

            assertThrows(
                    DuplicateEmailException.class,
                    () -> userService.registerRestaurantOwner("Bob", "alice@example.com")
            );
        }

        @Test
        @DisplayName("Different emails are not considered duplicates")
        void differentEmailsAllowed() {
            userService.registerCustomer("Alice", "alice@one.com");
            User bob = userService.registerCustomer("Bob", "bob@two.com");

            assertNotNull(bob.userId());
        }
    }

    // ── User-not-found ───────────────────────────────────────────────────

    @Nested
    @DisplayName("User not found scenarios")
    class UserNotFound {

        @Test
        @DisplayName("getUser with unknown id throws UserNotFoundException")
        void getUserUnknownId() {
            UserNotFoundException ex = assertThrows(
                    UserNotFoundException.class,
                    () -> userService.getUser("USR-nonexistent")
            );
            assertTrue(ex.getMessage().contains("USR-nonexistent"));
        }

        @Test
        @DisplayName("getUserByEmail with unknown email throws UserNotFoundException")
        void getUserByEmailUnknown() {
            assertThrows(
                    UserNotFoundException.class,
                    () -> userService.getUserByEmail("nobody@nowhere.com")
            );
        }
    }

    // ── Input validation / edge cases ────────────────────────────────────

    @Nested
    @DisplayName("Input validation")
    class InputValidation {

        @Test
        @DisplayName("Null name throws IllegalArgumentException")
        void nullNameThrows() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.registerCustomer(null, "x@y.com")
            );
        }

        @Test
        @DisplayName("Blank name throws IllegalArgumentException")
        void blankNameThrows() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.registerCustomer("   ", "x@y.com")
            );
        }

        @Test
        @DisplayName("Null email throws IllegalArgumentException")
        void nullEmailThrows() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.registerCustomer("Alice", null)
            );
        }

        @Test
        @DisplayName("Blank email throws IllegalArgumentException")
        void blankEmailThrows() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.registerCustomer("Alice", "  ")
            );
        }

        @Test
        @DisplayName("Null role throws IllegalArgumentException")
        void nullRoleThrows() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.registerUser("Alice", "a@b.com", null)
            );
        }

        @Test
        @DisplayName("getUserByEmail with blank email throws IllegalArgumentException")
        void getUserByEmailBlankThrows() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.getUserByEmail("  ")
            );
        }
    }

    // ── Lookup after registration ────────────────────────────────────────

    @Nested
    @DisplayName("Lookup after registration")
    class LookupAfterRegistration {

        @Test
        @DisplayName("getUser returns the registered user")
        void getUserById() {
            User registered = userService.registerCustomer("Alice", "alice@test.com");
            User fetched = userService.getUser(registered.userId());

            assertEquals(registered.userId(), fetched.userId());
            assertEquals("alice@test.com", fetched.email());
        }

        @Test
        @DisplayName("getUserByEmail returns the registered user (case-insensitive)")
        void getUserByEmail() {
            userService.registerDriver("Dave", "Dave@Drivers.com");
            User fetched = userService.getUserByEmail("dave@drivers.com");

            assertEquals("dave@drivers.com", fetched.email());
            assertEquals(UserRole.DRIVER, fetched.role());
        }
    }

    // ── Email trimming ───────────────────────────────────────────────────

    @Test
    @DisplayName("Email with leading/trailing spaces is trimmed and lowercased")
    void emailTrimmedAndLowercased() {
        User user = userService.registerCustomer("Eve", "  Eve@Example.COM  ");
        assertEquals("eve@example.com", user.email());
    }

    // ── Each user gets a unique id ───────────────────────────────────────

    @Test
    @DisplayName("Two users get distinct user ids")
    void uniqueIds() {
        User a = userService.registerCustomer("A", "a@x.com");
        User b = userService.registerDriver("B", "b@x.com");

        assertNotEquals(a.userId(), b.userId());
    }
}
