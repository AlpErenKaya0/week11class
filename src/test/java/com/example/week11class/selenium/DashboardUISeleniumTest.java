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

import com.example.week11class.model.User;
import com.example.week11class.repository.UserRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DashboardUISeleniumTest {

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

    // TEST_CASE_ID: DASHBOARD_DISPLAY_001 - UI Test: Unauthenticated access redirects
    @Test
    void testDashboardUI_UnauthenticatedAccess_RedirectsToLogin() {
        // Act
        driver.get("http://localhost:" + port + "/dashboard");

        // Wait for redirect
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Assert
        assertTrue(driver.getCurrentUrl().contains("/auth/login"),
                "Should redirect to login page for unauthenticated users");
    }

    // TEST_CASE_ID: TASK_CREATE_001 - UI Test: Create task on dashboard
    @Test
    void testDashboardUI_CreateTask_AddsTaskToList() {
        // Setup - Create user and login
        User user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .build();
        userRepository.save(user);

        // Act - Login
        driver.get("http://localhost:" + port + "/auth/login");
        driver.findElement(By.id("username")).sendKeys("testuser");
        driver.findElement(By.id("password")).sendKeys("password123");
        driver.findElement(By.cssSelector(".btn-login")).click();

        // Wait for redirect to dashboard
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Create task
        WebElement titleField = driver.findElement(By.id("title"));
        WebElement descriptionField = driver.findElement(By.id("description"));
        WebElement addTaskButton = driver.findElement(By.cssSelector(".btn-add-task"));

        titleField.sendKeys("New Task");
        descriptionField.sendKeys("Task Description");
        addTaskButton.click();

        // Wait for task to be added
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Assert - Task should be in the Active Tasks section
        driver.navigate().refresh();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertTrue(driver.getPageSource().contains("New Task"),
                "New task should appear on the dashboard");
    }

    // TEST_CASE_ID: TASK_CREATE_001 - UI Test: Task title validation
    @Test
    void testDashboardUI_CreateTaskWithoutTitle_ShowsValidationError() {
        // Setup - Create user and login
        User user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .build();
        userRepository.save(user);

        // Act - Login
        driver.get("http://localhost:" + port + "/auth/login");
        driver.findElement(By.id("username")).sendKeys("testuser");
        driver.findElement(By.id("password")).sendKeys("password123");
        driver.findElement(By.cssSelector(".btn-login")).click();

        // Wait for redirect to dashboard
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Try to create task without title
        WebElement titleField = driver.findElement(By.id("title"));
        WebElement addTaskButton = driver.findElement(By.cssSelector(".btn-add-task"));

        titleField.click();
        addTaskButton.click();

        // Assert - Check for error message or validation error
        try {
            WebElement errorMessage = driver.findElement(By.className("alert-danger"));
            assertTrue(errorMessage.isDisplayed(),
                    "Should show validation error for empty title");
        } catch (Exception e) {
            assertTrue(titleField.getAttribute("required") != null,
                    "Title field should have required attribute");
        }
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - UI Test: Logout functionality
    @Test
    void testDashboardUI_Logout_RedirectsToLogin() {
        // Setup - Create user and login
        User user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .build();
        userRepository.save(user);

        // Act - Login
        driver.get("http://localhost:" + port + "/auth/login");
        driver.findElement(By.id("username")).sendKeys("testuser");
        driver.findElement(By.id("password")).sendKeys("password123");
        driver.findElement(By.cssSelector(".btn-login")).click();

        // Wait for redirect to dashboard
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Logout
        WebElement logoutLink = driver.findElement(By.linkText("Logout"));
        logoutLink.click();

        // Wait for redirect
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Assert
        assertTrue(driver.getCurrentUrl().contains("/auth/login"),
                "Should redirect to login page after logout");
    }

    // TEST_CASE_ID: API_INTEGRATION_001 - UI Test: Navigate to API data page
    @Test
    void testDashboardUI_ViewApiData_NavigatesToApiDataPage() {
        // Setup - Create user and login
        User user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .build();
        userRepository.save(user);

        // Act - Login
        driver.get("http://localhost:" + port + "/auth/login");
        driver.findElement(By.id("username")).sendKeys("testuser");
        driver.findElement(By.id("password")).sendKeys("password123");
        driver.findElement(By.cssSelector(".btn-login")).click();

        // Wait for redirect to dashboard
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Click API data link
        WebElement apiDataLink = driver.findElement(By.linkText("External API Data"));
        apiDataLink.click();

        // Wait for page load
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Assert
        assertTrue(driver.getCurrentUrl().contains("/api-data"),
                "Should navigate to API data page");
    }
}
