package com.example.week11class.bdd;

import com.example.week11class.dto.TaskDTO;
import com.example.week11class.model.Task;
import com.example.week11class.model.User;
import com.example.week11class.repository.TaskRepository;
import com.example.week11class.repository.UserRepository;
import com.example.week11class.service.TaskService;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class TaskManagementStepDefinitions {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    private User currentUser;
    private List<TaskDTO> createdTasks;
    private Optional<TaskDTO> lastCreatedTask;

    @Before
    public void setup() {
        userRepository.deleteAll();
        taskRepository.deleteAll();
        createdTasks = new ArrayList<>();
    }

    // TEST_CASE_ID: TASK_CREATE_001 - Given step
    @Given("a user is logged in with username {string}")
    public void userIsLoggedIn(String username) {
        currentUser = User.builder()
                .username(username)
                .password("password123")
                .email(username + "@example.com")
                .fullName(username + " User")
                .build();
        currentUser = userRepository.save(currentUser);
    }

    // TEST_CASE_ID: TASK_CREATE_001 - When step
    @When("the user creates a task with title {string} and description {string}")
    public void userCreatesTaskWithDescription(String title, String description) {
        lastCreatedTask = taskService.createTask(currentUser, title, description);
        lastCreatedTask.ifPresent(createdTasks::add);
    }

    // TEST_CASE_ID: TASK_CREATE_001 - When step
    @When("the user creates a task with title {string}")
    public void userCreatesTaskWithoutDescription(String title) {
        lastCreatedTask = taskService.createTask(currentUser, title, null);
        lastCreatedTask.ifPresent(createdTasks::add);
    }

    // TEST_CASE_ID: TASK_CREATE_001 - Then step
    @Then("the task should appear in the active tasks list")
    public void taskAppearsInActiveList() {
        assertTrue(lastCreatedTask.isPresent(), "Task should be created");
        assertFalse(lastCreatedTask.get().getCompleted(), "Task should not be completed");
    }

    // TEST_CASE_ID: TASK_READ_001 - Given step
    @Given("the user has created tasks {string}, {string}, {string}")
    public void userHasCreatedMultipleTasks(String task1, String task2, String task3) {
        taskService.createTask(currentUser, task1, null).ifPresent(createdTasks::add);
        taskService.createTask(currentUser, task2, null).ifPresent(createdTasks::add);
        taskService.createTask(currentUser, task3, null).ifPresent(createdTasks::add);
    }

    // TEST_CASE_ID: TASK_READ_001 - Given step
    @Given("the user has created a task {string}")
    public void userHasCreatedTask(String title) {
        lastCreatedTask = taskService.createTask(currentUser, title, null);
        lastCreatedTask.ifPresent(createdTasks::add);
    }

    // TEST_CASE_ID: TASK_READ_001 - When step
    @When("the user views active tasks")
    public void userViewsActiveTasks() {
        createdTasks = taskService.getIncompleteTasks(currentUser);
    }

    // TEST_CASE_ID: TASK_READ_001 - Then step
    @Then("all active tasks should be displayed")
    public void allActiveTasksDisplayed() {
        assertFalse(createdTasks.isEmpty(), "Should have active tasks");
        createdTasks.forEach(task -> assertFalse(task.getCompleted(), "All tasks should be active"));
    }

    // TEST_CASE_ID: TASK_UPDATE_001 - When step
    @When("the user marks the task as completed")
    public void userMarksTaskCompleted() {
        if (lastCreatedTask.isPresent()) {
            Task task = taskRepository.findAll().stream()
                    .filter(t -> t.getTitle().equals(lastCreatedTask.get().getTitle()))
                    .findFirst()
                    .orElse(null);
            
            if (task != null) {
                taskService.updateTask(task.getId(), null, null, true);
            }
        }
    }

    // TEST_CASE_ID: TASK_UPDATE_001 - Then step
    @Then("the task should appear in the completed tasks list")
    public void taskAppearsInCompletedList() {
        List<TaskDTO> completedTasks = taskService.getCompletedTasks(currentUser);
        assertTrue(completedTasks.stream()
                .anyMatch(t -> t.getCompleted()),
                "Should have completed tasks");
    }

    // TEST_CASE_ID: TASK_DELETE_001 - When step
    @When("the user deletes the task")
    public void userDeletesTask() {
        if (lastCreatedTask.isPresent()) {
            Task task = taskRepository.findAll().stream()
                    .filter(t -> t.getTitle().equals(lastCreatedTask.get().getTitle()))
                    .findFirst()
                    .orElse(null);
            
            if (task != null) {
                taskService.deleteTask(task.getId());
            }
        }
    }

    // TEST_CASE_ID: TASK_DELETE_001 - Then step
    @Then("the task should no longer appear in the list")
    public void taskNoLongerInList() {
        List<TaskDTO> allTasks = taskService.getUserTasks(currentUser);
        assertTrue(allTasks.stream()
                .noneMatch(t -> t.getTitle().equals(lastCreatedTask.get().getTitle())),
                "Task should be deleted");
    }

    // TEST_CASE_ID: TASK_READ_001 - Given step
    @Given("the user has completed tasks {string}, {string}")
    public void userHasCompletedTasks(String task1, String task2) {
        Optional<TaskDTO> t1 = taskService.createTask(currentUser, task1, null);
        Optional<TaskDTO> t2 = taskService.createTask(currentUser, task2, null);
        
        if (t1.isPresent()) {
            Task task = taskRepository.findAll().stream()
                    .filter(t -> t.getTitle().equals(task1))
                    .findFirst()
                    .orElse(null);
            if (task != null) {
                taskService.updateTask(task.getId(), null, null, true);
            }
        }
        
        if (t2.isPresent()) {
            Task task = taskRepository.findAll().stream()
                    .filter(t -> t.getTitle().equals(task2))
                    .findFirst()
                    .orElse(null);
            if (task != null) {
                taskService.updateTask(task.getId(), null, null, true);
            }
        }
    }

    // TEST_CASE_ID: TASK_READ_001 - When step
    @When("the user views completed tasks")
    public void userViewsCompletedTasks() {
        createdTasks = taskService.getCompletedTasks(currentUser);
    }

    // TEST_CASE_ID: TASK_READ_001 - Then step
    @Then("all completed tasks should be displayed")
    public void allCompletedTasksDisplayed() {
        assertFalse(createdTasks.isEmpty(), "Should have completed tasks");
        createdTasks.forEach(task -> assertTrue(task.getCompleted(), "All tasks should be completed"));
    }
}
