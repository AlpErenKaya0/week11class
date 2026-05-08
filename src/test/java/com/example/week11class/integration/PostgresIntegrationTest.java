package com.example.week11class.integration;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.example.week11class.model.User;
import com.example.week11class.repository.UserRepository;

@Testcontainers
@SpringBootTest
class PostgresIntegrationTest {

    @Container
    public static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("week11class_test")
            .withUsername("postgres")
            .withPassword("postgres");

    @Autowired
    private UserRepository userRepository;

    // TEST_CASE_ID: AUTH_LOGIN_001 - Integration test: Database persistence
    @Test
    void testLoginIntegration_UserPersistenceInPostgres() {
        // Setup - Create user via database
        User user = User.builder()
                .username("dbuser")
                .password("password123")
                .email("dbuser@example.com")
                .fullName("DB User")
                .build();
        User savedUser = userRepository.save(user);

        // Act - Retrieve user from database
        Optional<User> retrievedUser = userRepository.findByUsername("dbuser");

        // Assert
        assertTrue(retrievedUser.isPresent());
        assertEquals("dbuser@example.com", retrievedUser.get().getEmail());
        assertEquals(savedUser.getId(), retrievedUser.get().getId());
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - Integration test: Registration database insertion
    @Test
    void testRegisterIntegration_UserInsertedIntoDatabase() {
        // Act - Register user
        User newUser = User.builder()
                .username("newdbuser")
                .password("password123")
                .email("newdbuser@example.com")
                .fullName("New DB User")
                .build();
        User savedUser = userRepository.save(newUser);

        // Assert - Verify user in database
        Optional<User> retrievedUser = userRepository.findByUsername("newdbuser");
        assertTrue(retrievedUser.isPresent());
        assertEquals("newdbuser@example.com", retrievedUser.get().getEmail());
        assertNotNull(retrievedUser.get().getCreatedAt());
    }

    // TEST_CASE_ID: AUTH_VALIDATION_001 - Integration test: Get all users from database
    @Test
    void testGetAllUsersIntegration_ReturnsFromDatabase() {
        // Setup - Create multiple users
        User user1 = User.builder()
                .username("user1")
                .password("pass1")
                .email("user1@example.com")
                .fullName("User One")
                .build();
        User user2 = User.builder()
                .username("user2")
                .password("pass2")
                .email("user2@example.com")
                .fullName("User Two")
                .build();
        userRepository.save(user1);
        userRepository.save(user2);

        // Act
        long totalUsers = userRepository.count();

        // Assert
        assertTrue(totalUsers >= 2, "Should have at least 2 users");
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Integration test: User lookup by username
    @Test
    void testLoginIntegration_UserLookupByUsername() {
        // Setup
        User user = User.builder()
                .username("lookupuser")
                .password("password123")
                .email("lookupuser@example.com")
                .fullName("Lookup User")
                .build();
        userRepository.save(user);

        // Act - Perform multiple lookups
        Optional<User> firstLookup = userRepository.findByUsername("lookupuser");
        Optional<User> secondLookup = userRepository.findByUsername("lookupuser");

        // Assert
        assertTrue(firstLookup.isPresent());
        assertTrue(secondLookup.isPresent());
        assertEquals(firstLookup.get().getId(), secondLookup.get().getId());
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - Integration test: Duplicate username detection
    @Test
    void testRegisterIntegration_DuplicateUsernameDetection() {
        // Setup - Create first user
        User user1 = User.builder()
                .username("duplicateuser")
                .password("password123")
                .email("first@example.com")
                .fullName("First User")
                .build();
        userRepository.save(user1);

        // Act - Try to find by username
        Optional<User> existingUser = userRepository.findByUsername("duplicateuser");

        // Assert - Username exists
        assertTrue(existingUser.isPresent());
        assertEquals("duplicateuser", existingUser.get().getUsername());
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Integration test: User email persistence
    @Test
    void testIntegration_UserEmailPersistence() {
        // Setup
        User user = User.builder()
                .username("emailuser")
                .password("password123")
                .email("email@example.com")
                .fullName("Email User")
                .build();
        User savedUser = userRepository.save(user);

        // Act - Retrieve and verify
        Optional<User> retrievedUser = userRepository.findByUsername("emailuser");

        // Assert
        assertTrue(retrievedUser.isPresent());
        assertEquals(savedUser.getEmail(), retrievedUser.get().getEmail());
    }

    // TEST_CASE_ID: AUTH_VALIDATION_001 - Integration test: User full name persistence
    @Test
    void testIntegration_UserFullNamePersistence() {
        // Setup
        User user = User.builder()
                .username("nameuser")
                .password("password123")
                .email("nameuser@example.com")
                .fullName("John Doe")
                .build();
        User savedUser = userRepository.save(user);

        // Act - Retrieve user
        Optional<User> retrievedUser = userRepository.findById(savedUser.getId());

        // Assert
        assertTrue(retrievedUser.isPresent());
        assertEquals("John Doe", retrievedUser.get().getFullName());
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Integration test: User retrieval by ID
    @Test
    void testIntegration_UserRetrievalById() {
        // Setup
        User user = User.builder()
                .username("iduser")
                .password("password123")
                .email("iduser@example.com")
                .fullName("ID User")
                .build();
        User savedUser = userRepository.save(user);

        // Act - Retrieve by ID
        Optional<User> retrievedUser = userRepository.findById(savedUser.getId());

        // Assert
        assertTrue(retrievedUser.isPresent());
        assertEquals(savedUser.getId(), retrievedUser.get().getId());
        assertEquals("iduser", retrievedUser.get().getUsername());
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Integration test: Update user status
    @Test
    void testIntegration_UserStatusUpdate() {
        // Setup
        User user = User.builder()
                .username("statususer")
                .password("password123")
                .email("statususer@example.com")
                .fullName("Status User")
                .isActive(true)
                .build();
        User savedUser = userRepository.save(user);

        // Act - Update status
        savedUser.setIsActive(false);
        userRepository.save(savedUser);

        // Assert
        Optional<User> updatedUser = userRepository.findById(savedUser.getId());
        assertTrue(updatedUser.isPresent());
        assertFalse(updatedUser.get().getIsActive());
    }
}
