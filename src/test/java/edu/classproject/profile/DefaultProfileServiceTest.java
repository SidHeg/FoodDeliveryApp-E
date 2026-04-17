package edu.classproject.profile;

import edu.classproject.user.DefaultUserService;
import edu.classproject.user.InMemoryUserRepository;
import edu.classproject.user.User;
import edu.classproject.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DefaultProfileServiceTest {

    private UserService userService;
    private ProfileService profileService;
    private String existingUserId;

    @BeforeEach
    void setUp() {
        userService = new DefaultUserService(new InMemoryUserRepository());
        profileService = new DefaultProfileService(new InMemoryProfileRepository(), userService);
        User user = userService.registerCustomer("Alice", "alice@example.edu");
        existingUserId = user.userId();
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private Address validAddress(String label) {
        return new Address(label, "123 Main St", "Springfield", "IL", "62701");
    }

    // ==================================================================
    // Address record validation
    // ==================================================================

    @Nested
    class AddressValidation {

        @Test
        void happyPath_allFieldsValid() {
            Address addr = new Address("Home", "1 Infinite Loop", "Cupertino", "CA", "95014");
            assertEquals("Home", addr.label());
            assertEquals("95014", addr.postalCode());
        }

        @Test
        void acceptsZipPlusFour() {
            Address addr = new Address("Work", "500 Park Ave", "New York", "NY", "10022-1234");
            assertEquals("10022-1234", addr.postalCode());
        }

        @Test
        void trimPostalCode() {
            Address addr = new Address("Work", "500 Park Ave", "New York", "NY", "  10022  ");
            assertEquals("10022", addr.postalCode());
        }

        @Test
        void rejectsBlankLabel() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> new Address("", "1 Main", "City", "ST", "12345"));
            assertTrue(ex.getMessage().contains("label"));
        }

        @Test
        void rejectsNullLabel() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Address(null, "1 Main", "City", "ST", "12345"));
        }

        @Test
        void rejectsBlankLine1() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Address("Home", "  ", "City", "ST", "12345"));
        }

        @Test
        void rejectsBlankCity() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Address("Home", "1 Main", "", "ST", "12345"));
        }

        @Test
        void rejectsBlankState() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Address("Home", "1 Main", "City", " ", "12345"));
        }

        @Test
        void rejectsBlankPostalCode() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Address("Home", "1 Main", "City", "ST", ""));
        }

        @Test
        void rejectsNonNumericPostalCode() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> new Address("Home", "1 Main", "City", "ST", "ABCDE"));
            assertTrue(ex.getMessage().contains("postalCode"));
        }

        @Test
        void rejectsTooShortPostalCode() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Address("Home", "1 Main", "City", "ST", "1234"));
        }

        @Test
        void rejectsTooLongLabelOver50() {
            String longLabel = "A".repeat(51);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> new Address(longLabel, "1 Main", "City", "ST", "12345"));
            assertTrue(ex.getMessage().contains("label"));
        }
    }

    // ==================================================================
    // upsertProfile
    // ==================================================================

    @Nested
    class UpsertProfile {

        @Test
        void createsNewProfile() {
            CustomerProfile p = profileService.upsertProfile(existingUserId, "5551234567");
            assertEquals(existingUserId, p.userId());
            assertEquals("5551234567", p.phoneNumber());
            assertTrue(p.addresses().isEmpty());
        }

        @Test
        void updatesPhoneOnExistingProfile() {
            profileService.upsertProfile(existingUserId, "5550001111");
            profileService.addAddress(existingUserId, validAddress("Home"));

            CustomerProfile updated = profileService.upsertProfile(existingUserId, "5559999999");
            assertEquals("5559999999", updated.phoneNumber());
            // addresses should be preserved
            assertEquals(1, updated.addresses().size());
        }

        @Test
        void throwsForUnknownUser() {
            assertThrows(IllegalArgumentException.class,
                    () -> profileService.upsertProfile("NONEXISTENT", "5551234567"));
        }

        @Test
        void throwsForBlankPhone() {
            assertThrows(IllegalArgumentException.class,
                    () -> profileService.upsertProfile(existingUserId, "  "));
        }

        @Test
        void throwsForNullPhone() {
            assertThrows(IllegalArgumentException.class,
                    () -> profileService.upsertProfile(existingUserId, null));
        }
    }

    // ==================================================================
    // addAddress
    // ==================================================================

    @Nested
    class AddAddress {

        @Test
        void addsFirstAddress() {
            profileService.upsertProfile(existingUserId, "5551000000");
            Address home = validAddress("Home");
            CustomerProfile p = profileService.addAddress(existingUserId, home);
            assertEquals(1, p.addresses().size());
            assertEquals("Home", p.addresses().get(0).label());
        }

        @Test
        void supportsAtLeastTwoAddresses() {
            profileService.upsertProfile(existingUserId, "5551000000");
            profileService.addAddress(existingUserId, validAddress("Home"));
            CustomerProfile p = profileService.addAddress(existingUserId, validAddress("Work"));
            assertEquals(2, p.addresses().size());
        }

        @Test
        void replacesAddressWithSameLabelCaseInsensitive() {
            profileService.upsertProfile(existingUserId, "5551000000");
            profileService.addAddress(existingUserId, new Address("home", "1 Old St", "OldCity", "IL", "60001"));
            CustomerProfile p = profileService.addAddress(existingUserId,
                    new Address("HOME", "2 New St", "NewCity", "IL", "60002"));

            // should still be one address, with the new data
            assertEquals(1, p.addresses().size());
            assertEquals("2 New St", p.addresses().get(0).line1());
        }

        @Test
        void createsImplicitProfileForUserWithoutOne() {
            // User with no prior upsert — addAddress should still work
            CustomerProfile p = profileService.addAddress(existingUserId, validAddress("Home"));
            assertEquals(1, p.addresses().size());
        }

        @Test
        void preservesOrderOfAddedAddresses() {
            profileService.upsertProfile(existingUserId, "5550000000");
            profileService.addAddress(existingUserId, validAddress("Home"));
            profileService.addAddress(existingUserId, validAddress("Work"));
            CustomerProfile p = profileService.addAddress(existingUserId, validAddress("Gym"));

            List<String> labels = p.addresses().stream().map(Address::label).toList();
            assertEquals(List.of("Home", "Work", "Gym"), labels);
        }

        @Test
        void throwsForUnknownUser() {
            assertThrows(IllegalArgumentException.class,
                    () -> profileService.addAddress("NONEXISTENT", validAddress("Home")));
        }

        @Test
        void rejectsInvalidAddress_blankCity() {
            profileService.upsertProfile(existingUserId, "5550000000");
            assertThrows(IllegalArgumentException.class,
                    () -> profileService.addAddress(existingUserId,
                            new Address("Home", "1 Main", "", "IL", "62701")));
        }
    }

    // ==================================================================
    // removeAddress
    // ==================================================================

    @Nested
    class RemoveAddress {

        @Test
        void removesExistingAddressByLabel() {
            profileService.upsertProfile(existingUserId, "5551000000");
            profileService.addAddress(existingUserId, validAddress("Home"));
            profileService.addAddress(existingUserId, validAddress("Work"));

            CustomerProfile p = profileService.removeAddress(existingUserId, "Home");
            assertEquals(1, p.addresses().size());
            assertEquals("Work", p.addresses().get(0).label());
        }

        @Test
        void removeIsCaseInsensitive() {
            profileService.upsertProfile(existingUserId, "5551000000");
            profileService.addAddress(existingUserId, validAddress("Home"));
            CustomerProfile p = profileService.removeAddress(existingUserId, "HOME");
            assertTrue(p.addresses().isEmpty());
        }

        @Test
        void noOpWhenLabelNotFound() {
            profileService.upsertProfile(existingUserId, "5551000000");
            profileService.addAddress(existingUserId, validAddress("Home"));
            CustomerProfile p = profileService.removeAddress(existingUserId, "DoesNotExist");
            assertEquals(1, p.addresses().size());
        }

        @Test
        void throwsWhenProfileDoesNotExist() {
            // User exists but has no profile at all
            User other = userService.registerCustomer("Bob", "bob@example.edu");
            assertThrows(IllegalArgumentException.class,
                    () -> profileService.removeAddress(other.userId(), "Home"));
        }

        @Test
        void throwsForUnknownUser() {
            assertThrows(IllegalArgumentException.class,
                    () -> profileService.removeAddress("GHOST", "Home"));
        }
    }

    // ==================================================================
    // getProfile
    // ==================================================================

    @Nested
    class GetProfile {

        @Test
        void returnsProfileAfterUpsert() {
            profileService.upsertProfile(existingUserId, "5551234567");
            CustomerProfile p = profileService.getProfile(existingUserId);
            assertEquals(existingUserId, p.userId());
            assertEquals("5551234567", p.phoneNumber());
        }

        @Test
        void throwsWhenNoProfileExists() {
            User other = userService.registerCustomer("Carol", "carol@example.edu");
            assertThrows(IllegalArgumentException.class,
                    () -> profileService.getProfile(other.userId()));
        }

        @Test
        void throwsForCompletelyUnknownId() {
            assertThrows(IllegalArgumentException.class,
                    () -> profileService.getProfile("UNKNOWN-999"));
        }
    }

    // ==================================================================
    // getAddresses
    // ==================================================================

    @Nested
    class GetAddresses {

        @Test
        void returnsEmptyListWhenNoAddresses() {
            profileService.upsertProfile(existingUserId, "5550000000");
            List<Address> addresses = profileService.getAddresses(existingUserId);
            assertTrue(addresses.isEmpty());
        }

        @Test
        void returnsAllStoredAddresses() {
            profileService.upsertProfile(existingUserId, "5550000000");
            profileService.addAddress(existingUserId, validAddress("Home"));
            profileService.addAddress(existingUserId, validAddress("Work"));
            List<Address> addresses = profileService.getAddresses(existingUserId);
            assertEquals(2, addresses.size());
        }

        @Test
        void throwsWhenNoProfile() {
            User other = userService.registerCustomer("Dave", "dave@example.edu");
            assertThrows(IllegalArgumentException.class,
                    () -> profileService.getAddresses(other.userId()));
        }
    }

    // ==================================================================
    // End-to-end scenario
    // ==================================================================

    @Test
    void fullAddressBookLifecycle() {
        // 1. create profile
        profileService.upsertProfile(existingUserId, "5550001234");

        // 2. add two addresses
        profileService.addAddress(existingUserId, new Address("Home", "100 Elm St", "Chicago", "IL", "60601"));
        profileService.addAddress(existingUserId, new Address("Work", "200 Oak Ave", "Chicago", "IL", "60602"));

        // 3. update phone
        profileService.upsertProfile(existingUserId, "5559998888");

        // 4. update existing address by same label
        profileService.addAddress(existingUserId,
                new Address("Home", "999 Pine Rd", "Evanston", "IL", "60201"));

        CustomerProfile p = profileService.getProfile(existingUserId);
        assertEquals("5559998888", p.phoneNumber());
        assertEquals(2, p.addresses().size());  // still 2 — Home replaced, Work kept
        assertEquals("999 Pine Rd", p.addresses().stream()
                .filter(a -> a.label().equals("Home")).findFirst().orElseThrow().line1());

        // 5. remove Work
        profileService.removeAddress(existingUserId, "Work");
        assertEquals(1, profileService.getAddresses(existingUserId).size());
    }
}
