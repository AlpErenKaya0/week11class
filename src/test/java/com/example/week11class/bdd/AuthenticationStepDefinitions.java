package com.example.week11class.bdd;

import com.example.week11class.dto.LoginRequest;
import com.example.week11class.dto.RegisterRequest;
import com.example.week11class.model.User;
import com.example.week11class.repository.UserRepository;
import com.example.week11class.service.UserService;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class AuthenticationStepDefinitions {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    private Optional<User> loginResult;
    private Optional<User> registrationResult;
    private Exception lastException;
    private String lastPassword;
    private String lastConfirmPassword;

    @Before
    public void setup() {
        userRepository.deleteAll();
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Given step
    @Given("the user has an account with username {string} and password {string}")
    public void userHasAccount(String username, String password) {
        User user = User.builder()
                .username(username)
                .password(password)
                .email(username + "@example.com")
                .fullName(username + " User")
                .build();
        userRepository.save(user);
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - When step
    @When("the user logs in with username {string} and password {string}")
    public void userLogsIn(String username, String password) {
        LoginRequest request = LoginRequest.builder()
                .username(username)
                .password(password)
                .build();
        loginResult = userService.login(request);
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Then step
    @Then("the user should be authenticated successfully")
    public void userAuthenticatedSuccessfully() {
        assertTrue(loginResult.isPresent(), "Login should be successful");
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Then step
    @Then("the user should receive an authentication error")
    public void userReceivesAuthenticationError() {
        assertTrue(loginResult.isEmpty(), "Login should fail");
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - Given step
    @Given("no user exists with username {string}")
    public void noUserExists(String username) {
        assertFalse(userRepository.findByUsername(username).isPresent(),
                "User should not exist");
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - Given step
    @Given("a user exists with username {string}")
    public void userExists(String username) {
        User user = User.builder()
                .username(username)
                .password("password123")
                .email(username + "@example.com")
                .fullName(username + " User")
                .build();
        userRepository.save(user);
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - When step
    @When("the user registers with username {string}, email {string}, fullName {string}, password {string}")
    public void userRegisters(String username, String email, String fullName, String password) {
        RegisterRequest request = RegisterRequest.builder()
                .username(username)
                .password(password)
                .confirmPassword(password)
                .email(email)
                .fullName(fullName)
                .build();
        registrationResult = userService.register(request);
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - Then step
    @Then("the user should be registered successfully")
    public void userRegisteredSuccessfully() {
        assertTrue(registrationResult.isPresent(), "Registration should be successful");
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - Then step
    @Then("the user should receive a registration error")
    public void userReceivesRegistrationError() {
        assertTrue(registrationResult.isEmpty(), "Registration should fail");
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - When step
    @When("the user tries to register with password {string}")
    public void userTriesRegisterWithShortPassword(String password) {
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser2")
                .password(password)
                .confirmPassword(password)
                .email("test@example.com")
                .fullName("Test User")
                .build();
        registrationResult = userService.register(request);
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - When step
    @When("the user tries to register with password {string} and confirmPassword {string}")
    public void userTriesRegisterWithMismatchedPasswords(String password, String confirmPassword) {
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser3")
                .password(password)
                .confirmPassword(confirmPassword)
                .email("test@example.com")
                .fullName("Test User")
                .build();
        registrationResult = userService.register(request);
    }
}
