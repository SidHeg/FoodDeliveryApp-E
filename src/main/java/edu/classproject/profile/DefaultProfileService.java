package edu.classproject.profile;

import edu.classproject.user.UserService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DefaultProfileService implements ProfileService {

    private final ProfileRepository profileRepository;
    private final UserService userService;

    public DefaultProfileService(ProfileRepository profileRepository, UserService userService) {
        this.profileRepository = profileRepository;
        this.userService = userService;
    }

    @Override
    public CustomerProfile upsertProfile(String userId, String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("phoneNumber must not be blank");
        }
        // Verify the user exists — throws if not found
        userService.getUser(userId);

        CustomerProfile existing = profileRepository.findByUserId(userId).orElse(null);
        List<Address> addresses = existing != null ? existing.addresses() : List.of();

        CustomerProfile updated = new CustomerProfile(userId, phoneNumber, addresses);
        profileRepository.save(updated);
        return updated;
    }

    @Override
    public CustomerProfile addAddress(String userId, Address address) {
        // Verify the user exists — throws if not found
        userService.getUser(userId);

        CustomerProfile existing = profileRepository.findByUserId(userId)
                .orElse(new CustomerProfile(userId, "", List.of()));

        // Replace by label (case-insensitive) or append
        List<Address> updated = new ArrayList<>(existing.addresses());
        updated.removeIf(a -> a.label().equalsIgnoreCase(address.label()));
        updated.add(address);

        CustomerProfile profile = new CustomerProfile(userId, existing.phoneNumber(), List.copyOf(updated));
        profileRepository.save(profile);
        return profile;
    }

    @Override
    public CustomerProfile removeAddress(String userId, String addressLabel) {
        // Verify the user exists — throws if not found
        userService.getUser(userId);

        CustomerProfile existing = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found for userId: " + userId));

        List<Address> updated = existing.addresses().stream()
                .filter(a -> !a.label().equalsIgnoreCase(addressLabel))
                .toList();

        CustomerProfile profile = new CustomerProfile(userId, existing.phoneNumber(), updated);
        profileRepository.save(profile);
        return profile;
    }

    @Override
    public CustomerProfile getProfile(String userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found for userId: " + userId));
    }

    @Override
    public List<Address> getAddresses(String userId) {
        return getProfile(userId).addresses();
    }
}
