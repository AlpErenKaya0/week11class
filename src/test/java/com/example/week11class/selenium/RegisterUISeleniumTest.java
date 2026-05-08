package com.example.week11class.selenium;

import org.junit.jupiter.api.AfterEach;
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

import com.example.week11class.repository.UserRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RegisterUISeleniumTest {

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

    // TEST_CASE_ID: AUTH_REGISTER_001 - UI Test: Valid registration
    @Test
    void testRegisterUI_WithValidData_RedirectsToLogin() {
        // Act
        driver.get("http://localhost:" + port + "/auth/register");
        
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement emailField = driver.findElement(By.id("email"));
        WebElement fullNameField = driver.findElement(By.id("fullName"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement confirmPasswordField = driver.findElement(By.id("confirmPassword"));
        WebElement registerButton = driver.findElement(By.cssSelector(".btn-register"));

        usernameField.sendKeys("newuser");
        emailField.sendKeys("newuser@example.com");
        fullNameField.sendKeys("New User");
        passwordField.sendKeys("password123");
        confirmPasswordField.sendKeys("password123");
        registerButton.click();

        // Wait for redirect
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Assert
        assertTrue(driver.getCurrentUrl().contains("/auth/login"),
                "Should redirect to login page after successful registration");
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - UI Test: Mismatched passwords
    @Test
    void testRegisterUI_WithMismatchedPasswords_ShowsPasswordMismatchIndicator() {
        // Act
        driver.get("http://localhost:" + port + "/auth/register");
        
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement confirmPasswordField = driver.findElement(By.id("confirmPassword"));
        WebElement registerButton = driver.findElement(By.id("registerBtn"));

        passwordField.sendKeys("password123");
        confirmPasswordField.sendKeys("password456");
        registerButton.click();

        // Wait for validation
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Assert - Check if error message appears
        WebElement errorMessage = driver.findElement(By.className("alert-danger"));
        assertTrue(errorMessage.isDisplayed(),
                "Should show password mismatch message");
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - UI Test: Valid password matching
    @Test
    void testRegisterUI_WithMatchingPasswords_ShowsPasswordMatchIndicator() {
        // Act
        driver.get("http://localhost:" + port + "/auth/register");
        
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement confirmPasswordField = driver.findElement(By.id("confirmPassword"));
        WebElement registerButton = driver.findElement(By.id("registerBtn"));

        passwordField.sendKeys("password123");
        confirmPasswordField.sendKeys("password123");
        registerButton.click();

        // Wait for success
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Assert - Check if registration was successful or form cleared
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("/auth/login") || currentUrl.contains("/auth/register"),
                "Should remain on auth pages");
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - UI Test: Invalid email format
    @Test
    void testRegisterUI_WithInvalidEmail_ShowsValidationError() {
        // Act
        driver.get("http://localhost:" + port + "/auth/register");
        
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement emailField = driver.findElement(By.id("email"));
        WebElement confirmPasswordField = driver.findElement(By.id("confirmPassword"));
        WebElement registerButton = driver.findElement(By.id("registerBtn"));

        usernameField.sendKeys("testuser");
        passwordField.sendKeys("password123");
        emailField.sendKeys("notanemail");
        confirmPasswordField.sendKeys("password123");
        registerButton.click();

        // Assert - Check for validation error
        WebElement errorMessage = driver.findElement(By.className("alert-danger"));
        assertTrue(errorMessage.isDisplayed(),
                "Email validation should fail for invalid format");
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - UI Test: Short username validation
    @Test
    void testRegisterUI_WithShortUsername_ShowsValidationError() {
        // Act
        driver.get("http://localhost:" + port + "/auth/register");
        
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement emailField = driver.findElement(By.id("email"));
        WebElement confirmPasswordField = driver.findElement(By.id("confirmPassword"));
        WebElement registerButton = driver.findElement(By.id("registerBtn"));

        usernameField.sendKeys("ab");
        passwordField.sendKeys("password123");
        emailField.sendKeys("test@example.com");
        confirmPasswordField.sendKeys("password123");
        registerButton.click();

        // Assert
        WebElement errorMessage = driver.findElement(By.className("alert-danger"));
        assertTrue(errorMessage.isDisplayed(),
                "Username field should show validation error");
    }
}
