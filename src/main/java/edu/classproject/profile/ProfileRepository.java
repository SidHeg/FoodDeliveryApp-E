package edu.classproject.profile;

import java.util.Optional;

public interface ProfileRepository {
    void save(CustomerProfile profile);

    Optional<CustomerProfile> findByUserId(String userId);
}
