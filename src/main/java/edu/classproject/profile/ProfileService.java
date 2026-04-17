package edu.classproject.profile;

import java.util.List;

/**
 * Manages customer profiles and their address books.
 *
 * Integration points:
 * - Depends on {@code edu.classproject.user.UserService} to verify a user exists
 *   before a profile may be created or modified.
 *
 * Assumptions:
 * - A profile is keyed by userId (1-to-1 with a User).
 * - Addresses are identified by their label (case-insensitive). Adding an
 *   address whose label already exists replaces the existing entry.
 * - Phone numbers are stored as supplied; basic non-blank validation only.
 * - upsertProfile throws when the userId is not found in the user module.
 */
public interface ProfileService {

    /**
     * Creates or updates the profile for an existing user.
     *
     * @throws IllegalArgumentException if userId does not correspond to a known user
     * @throws IllegalArgumentException if phoneNumber is blank
     */
    CustomerProfile upsertProfile(String userId, String phoneNumber);

    /**
     * Adds (or replaces by label) an address on the user's profile.
     * The profile is created with a blank phone if it does not yet exist,
     * but the user must already exist.
     *
     * @throws IllegalArgumentException if userId does not correspond to a known user
     */
    CustomerProfile addAddress(String userId, Address address);

    /**
     * Removes the address matching the given label (case-insensitive).
     * If no such label exists the profile is returned unchanged.
     *
     * @throws IllegalArgumentException if userId does not correspond to a known user
     */
    CustomerProfile removeAddress(String userId, String addressLabel);

    /**
     * Returns the profile for the given user.
     *
     * @throws IllegalArgumentException if no profile exists for userId
     */
    CustomerProfile getProfile(String userId);

    /**
     * Returns all addresses for the given user.
     *
     * @throws IllegalArgumentException if no profile exists for userId
     */
    List<Address> getAddresses(String userId);
}
