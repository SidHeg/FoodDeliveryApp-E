package edu.classproject.support;

import java.util.Set;

public class MockUserService {
    private static final Set<String> VALID_USERS = Set.of("user1", "user2", "user3");

    public boolean isValidUser(String userId) {
        return userId != null && VALID_USERS.contains(userId);
    }
}
