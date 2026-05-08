package com.example.week11class.selenium;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.example.week11class.model.User;
import com.example.week11class.repository.UserRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LoginUISeleniumTest {

    @LocalServerPort
    private int port;

    private WebDriver driver;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
        
        userRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - UI Test: Valid login
    @Test
    void testLoginUI_WithValidCredentials_RedirectsToDashboard() {
        // Setup
        User user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .build();
        userRepository.save(user);

        // Act
        driver.get("http://localhost:" + port + "/auth/login");
        
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector(".btn-login"));

        usernameField.sendKeys("testuser");
        passwordField.sendKeys("password123");
        loginButton.click();

        // Wait for redirect
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Assert
        assertTrue(driver.getCurrentUrl().contains("/dashboard"),
                "Should redirect to dashboard after successful login");
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - UI Test: Invalid login
    @Test
    void testLoginUI_WithInvalidCredentials_ShowsErrorMessage() {
        // Act
        driver.get("http://localhost:" + port + "/auth/login");
        
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector(".btn-login"));

        usernameField.sendKeys("wronguser");
        passwordField.sendKeys("wrongpassword");
        loginButton.click();

        // Wait for error display
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Assert
        assertTrue(driver.getCurrentUrl().contains("/auth/login"),
                "Should remain on login page after failed login");
        
        WebElement errorAlert = driver.findElement(By.id("errorAlert"));
        assertNotNull(errorAlert);
        assertTrue(errorAlert.getText().contains("Login Failed"),
                "Error message should be displayed");
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - UI Test: Form validation with short username
    @Test
    void testLoginUI_WithShortUsername_ShowsValidationError() {
        // Act
        driver.get("http://localhost:" + port + "/auth/login");
        
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement submitButton = driver.findElement(By.id("loginBtn"));

        usernameField.sendKeys("ab");
        passwordField.sendKeys("password123");
        submitButton.click();

        // Assert - Check if validation error appears
        WebElement errorMessage = driver.findElement(By.className("alert-danger"));
        assertTrue(errorMessage.isDisplayed(),
                "Validation error should be displayed for short username");
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - UI Test: Registration page navigation
    @Test
    void testLoginUI_ClickRegisterLink_NavigatesToRegisterPage() {
        // Act
        driver.get("http://localhost:" + port + "/auth/login");
        
        WebElement registerLink = driver.findElement(By.linkText("Register here"));
        registerLink.click();

        // Assert
        assertTrue(driver.getCurrentUrl().contains("/auth/register"),
                "Should navigate to register page");
    }
}
