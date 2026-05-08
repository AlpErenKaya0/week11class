package com.example.week11class.controller;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.example.week11class.model.User;
import com.example.week11class.repository.UserRepository;
import com.example.week11class.service.UserService;

import io.restassured.RestAssured;
import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthApiControllerHttpTest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        userRepository.deleteAll();
    }

    @Test
    void testHttpLogin_WithValidCredentials_Returns200() {
        User user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .build();
        userRepository.save(user);

        given()
            .contentType(ContentType.JSON)
            .body("{\"username\":\"testuser\",\"password\":\"password123\"}")
        .when()
            .post("/api/auth/login")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("username", equalTo("testuser"));
    }

    @Test
    void testHttpLogin_WithInvalidCredentials_Returns401() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"username\":\"nonexistent\",\"password\":\"wrong\"}")
        .when()
            .post("/api/auth/login")
        .then()
            .statusCode(401)
            .body("success", equalTo("false"))
            .body("error", notNullValue());
    }

    @Test
    void testHttpRegister_WithValidData_Returns201() {
        String requestBody = "{" +
                "\"username\":\"newuser\"," +
                "\"password\":\"password123\"," +
                "\"confirmPassword\":\"password123\"," +
                "\"email\":\"newuser@example.com\"," +
                "\"fullName\":\"New User\"" +
                "}";

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post("/api/auth/register")
        .then()
            .statusCode(201)
            .body("success", equalTo(true))
            .body("username", equalTo("newuser"));
    }

    @Test
    void testHttpRegister_WithDuplicateUsername_Returns400() {
        User user = User.builder()
                .username("existinguser")
                .password("password123")
                .email("existing@example.com")
                .fullName("Existing User")
                .build();
        userRepository.save(user);

        String requestBody = "{" +
                "\"username\":\"existinguser\"," +
                "\"password\":\"password123\"," +
                "\"confirmPassword\":\"password123\"," +
                "\"email\":\"new@example.com\"," +
                "\"fullName\":\"New User\"" +
                "}";

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post("/api/auth/register")
        .then()
            .statusCode(400)
            .body("success", equalTo("false"));
    }

    @Test
    void testHttpCreateTask_WithValidData_Returns201() {
        User user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .build();
        User savedUser = userRepository.save(user);

        given()
            .contentType(ContentType.URLENC)
            .formParam("title", "Test Task")
            .formParam("description", "Test Description")
        .when()
            .post("/api/auth/users/" + savedUser.getId() + "/tasks")
        .then()
            .statusCode(201)
            .body("title", equalTo("Test Task"))
            .body("completed", equalTo(false));
    }

    @Test
    void testHttpGetUserTasks_ReturnsUserTasks() {
        User user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .build();
        User savedUser = userRepository.save(user);

        given()
        .when()
            .get("/api/auth/users/" + savedUser.getId() + "/tasks")
        .then()
            .statusCode(200)
            .body("$", hasSize(0));
    }

    @Test
    void testHttpUpdateTask_UpdatesTask() {
        User user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .fullName("Test User")
                .build();
        User savedUser = userRepository.save(user);

        // Önce task oluştur
        io.restassured.response.Response response = given()
            .contentType(ContentType.URLENC)
            .formParam("title", "Original Task")
        .when()
            .post("/api/auth/users/" + savedUser.getId() + "/tasks");

        Long taskId = response.jsonPath().getLong("id");

        given()
            .contentType(ContentType.URLENC)
            .formParam("title", "Updated Task")
            .formParam("completed", true)
        .when()
            .put("/api/auth/tasks/" + taskId)
        .then()
            .statusCode(200)
            .body("title", equalTo("Updated Task"));
    }

    @Test
    void testHttpDeleteTask_WithNonExistentId_Returns404() {
        given()
        .when()
            .delete("/api/auth/tasks/999")
        .then()
            .statusCode(404)
            .body("error", notNullValue());
    }
}