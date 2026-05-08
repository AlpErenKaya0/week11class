package com.example.week11class.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.week11class.dto.LoginRequest;
import com.example.week11class.dto.RegisterRequest;
import com.example.week11class.dto.TaskDTO;
import com.example.week11class.model.User;
import com.example.week11class.service.TaskService;
import com.example.week11class.service.UserService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {
    private final UserService userService;
    private final TaskService taskService;

    @Autowired
    public AuthApiController(UserService userService, TaskService taskService) {
        this.userService = userService;
        this.taskService = taskService;
    }

    // TEST_CASE_ID: AUTH_LOGIN_001 - REST API login endpoint
    @PostMapping("/login")
    public ResponseEntity<?> apiLogin(@RequestBody LoginRequest request) {
        Optional<User> userOptional = userService.login(request);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Login successful");
            response.put("userId", user.getId());
            response.put("username", user.getUsername());
            return ResponseEntity.ok(response);
        } else {
            Map<String, String> response = new HashMap<>();
            response.put("success", "false");
            response.put("error", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    // TEST_CASE_ID: AUTH_REGISTER_001 - REST API registration endpoint
    @PostMapping("/register")
    public ResponseEntity<?> apiRegister(@RequestBody RegisterRequest request) {
        Optional<User> userOptional = userService.register(request);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Registration successful");
            response.put("userId", user.getId());
            response.put("username", user.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            Map<String, String> response = new HashMap<>();
            response.put("success", "false");
            response.put("error", "Registration failed. Please check your inputs.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    // TEST_CASE_ID: TASK_CREATE_001 - REST API create task endpoint
    @PostMapping("/users/{userId}/tasks")
    public ResponseEntity<?> createTask(@PathVariable Long userId, 
                                       @RequestParam String title,
                                       @RequestParam(required = false) String description) {
        Optional<User> userOptional = userService.getUserById(userId);

        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found"));
        }

        Optional<TaskDTO> taskOptional = taskService.createTask(userOptional.get(), title, description);

        if (taskOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(taskOptional.get());
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Failed to create task"));
        }
    }

    // TEST_CASE_ID: TASK_READ_001 - REST API get user tasks endpoint
    @GetMapping("/users/{userId}/tasks")
    public ResponseEntity<?> getUserTasks(@PathVariable Long userId) {
        Optional<User> userOptional = userService.getUserById(userId);

        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found"));
        }

        java.util.List<TaskDTO> tasks = taskService.getUserTasks(userOptional.get());
        return ResponseEntity.ok(tasks);
    }

    // TEST_CASE_ID: TASK_UPDATE_001 - REST API update task endpoint
    @PutMapping("/tasks/{taskId}")
    public ResponseEntity<?> updateTask(@PathVariable Long taskId,
                                        @RequestParam(required = false) String title,
                                        @RequestParam(required = false) String description,
                                        @RequestParam(required = false) Boolean completed) {
        Optional<TaskDTO> taskOptional = taskService.updateTask(taskId, title, description, completed);

        if (taskOptional.isPresent()) {
            return ResponseEntity.ok(taskOptional.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Task not found"));
        }
    }

    // TEST_CASE_ID: TASK_DELETE_001 - REST API delete task endpoint
    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<?> deleteTask(@PathVariable Long taskId) {
        boolean deleted = taskService.deleteTask(taskId);

        if (deleted) {
            return ResponseEntity.ok(Map.of("message", "Task deleted successfully"));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Task not found"));
        }
    }
}
