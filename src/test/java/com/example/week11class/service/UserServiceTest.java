package com.example.week11class.service;

import com.example.week11class.client.ExternalApiClient;
import com.example.week11class.dto.LoginRequest;
import com.example.week11class.dto.RegisterRequest;
import com.example.week11class.model.User;
import com.example.week11class.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ExternalApiClient apiClient;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Valid login with correct credentials
    @Test
    void testLogin_WithValidCredentials_ReturnsUser() {
        LoginRequest request = LoginRequest.builder()
                .username("testuser")
                .password("password123")
                .build();

        User expectedUser = User.builder()
                .id(1L)
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(expectedUser));
        when(userRepository.findAll()).thenReturn(List.of(expectedUser));

        Optional<User> result = userService.login(request);

        assertTrue(result.isPresent());
        assertEquals("testuser", result.get().getUsername());
        verify(userRepository, times(1)).save(any(User.class));
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Login with non-existent user
    @Test
    void testLogin_WithNonExistentUser_ReturnsEmpty() {
        LoginRequest request = LoginRequest.builder()
                .username("nonexistent")
                .password("password123")
                .build();

        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        Optional<User> result = userService.login(request);

        assertTrue(result.isEmpty());
        verify(userRepository, never()).save(any(User.class));
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Login with incorrect password
    @Test
    void testLogin_WithIncorrectPassword_ReturnsEmpty() {
        LoginRequest request = LoginRequest.builder()
                .username("testuser")
                .password("wrongpassword")
                .build();

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userRepository.findAll()).thenReturn(List.of(user));

        Optional<User> result = userService.login(request);

        assertTrue(result.isEmpty());
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Login with null request
    @Test
    void testLogin_WithNullRequest_ReturnsEmpty() {
        Optional<User> result = userService.login(null);

        assertTrue(result.isEmpty());
        verify(userRepository, never()).save(any(User.class));
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - Valid registration
    @Test
    void testRegister_WithValidData_ReturnsUser() {
        RegisterRequest request = RegisterRequest.builder()
                .username("newuser")
                .password("password123")
                .confirmPassword("password123")
                .email("newuser@example.com")
                .fullName("New User")
                .build();

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);

        User savedUser = User.builder()
                .id(2L)
                .username("newuser")
                .password("password123")
                .email("newuser@example.com")
                .fullName("New User")
                .build();

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        Optional<User> result = userService.register(request);

        assertTrue(result.isPresent());
        assertEquals("newuser", result.get().getUsername());
        verify(userRepository, times(1)).save(any(User.class));
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - Registration with short username
    @Test
    void testRegister_WithShortUsername_ReturnsEmpty() {
        RegisterRequest request = RegisterRequest.builder()
                .username("ab")
                .password("password123")
                .confirmPassword("password123")
                .email("user@example.com")
                .fullName("User")
                .build();

        Optional<User> result = userService.register(request);

        assertTrue(result.isEmpty());
        verify(userRepository, never()).save(any(User.class));
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - Registration with mismatched passwords
    @Test
    void testRegister_WithMismatchedPasswords_ReturnsEmpty() {
        RegisterRequest request = RegisterRequest.builder()
                .username("newuser")
                .password("password123")
                .confirmPassword("password456")
                .email("user@example.com")
                .fullName("New User")
                .build();

        Optional<User> result = userService.register(request);

        assertTrue(result.isEmpty());
        verify(userRepository, never()).save(any(User.class));
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - Registration with existing username
    @Test
    void testRegister_WithExistingUsername_ReturnsEmpty() {
        RegisterRequest request = RegisterRequest.builder()
                .username("existinguser")
                .password("password123")
                .confirmPassword("password123")
                .email("new@example.com")
                .fullName("New User")
                .build();

        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        Optional<User> result = userService.register(request);

        assertTrue(result.isEmpty());
        verify(userRepository, never()).save(any(User.class));
    }

    // TEST_CASE_ID: AUTH_VALIDATION_001 - Get all users
    @Test
    void testGetAllUsers_ReturnsUserList() {
        List<User> users = new ArrayList<>();
        users.add(User.builder().id(1L).username("user1").build());
        users.add(User.builder().id(2L).username("user2").build());

        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
        verify(userRepository, times(1)).findAll();
    }

    // TEST_CASE_ID: API_INTEGRATION_001 - Get external API data
    @Test
    void testGetExternalApiData_ReturnsApiData() {
        ExternalApiClient.GithubUser user = new ExternalApiClient.GithubUser();
        user.setLogin("testuser");
        user.setId(12345L);

        List<ExternalApiClient.GithubUser> expectedList = List.of(user);

        when(apiClient.getGithubUsers()).thenReturn(expectedList);

        List<ExternalApiClient.GithubUser> result = userService.getExternalApiData();

        assertEquals(1, result.size());
        assertEquals("testuser", result.get(0).getLogin());
        verify(apiClient, times(1)).getGithubUsers();
    }
}
