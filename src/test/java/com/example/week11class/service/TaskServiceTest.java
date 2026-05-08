package com.example.week11class.service;

import com.example.week11class.dto.TaskDTO;
import com.example.week11class.model.Task;
import com.example.week11class.model.User;
import com.example.week11class.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private User testUser;
    private Task testTask;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .fullName("Test User")
                .build();

        testTask = Task.builder()
                .id(1L)
                .user(testUser)
                .title("Test Task")
                .description("Test Description")
                .completed(false)
                .build();
    }

    // TEST_CASE_ID: TASK_CREATE_001 - Create task successfully
    @Test
    void testCreateTask_WithValidData_ReturnsTaskDTO() {
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        Optional<TaskDTO> result = taskService.createTask(testUser, "Test Task", "Test Description");

        assertTrue(result.isPresent());
        assertEquals("Test Task", result.get().getTitle());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    // TEST_CASE_ID: TASK_CREATE_001 - Create task with null user
    @Test
    void testCreateTask_WithNullUser_ReturnsEmpty() {
        Optional<TaskDTO> result = taskService.createTask(null, "Task", "Description");

        assertTrue(result.isEmpty());
        verify(taskRepository, never()).save(any(Task.class));
    }

    // TEST_CASE_ID: TASK_CREATE_001 - Create task with null title
    @Test
    void testCreateTask_WithNullTitle_ReturnsEmpty() {
        Optional<TaskDTO> result = taskService.createTask(testUser, null, "Description");

        assertTrue(result.isEmpty());
        verify(taskRepository, never()).save(any(Task.class));
    }

    // TEST_CASE_ID: TASK_CREATE_001 - Create task with title exceeding character limit
    @Test
    void testCreateTask_WithTitleExceedingLimit_ReturnsEmpty() {
        String longTitle = "a".repeat(201);
        Optional<TaskDTO> result = taskService.createTask(testUser, longTitle, "Description");

        assertTrue(result.isEmpty());
        verify(taskRepository, never()).save(any(Task.class));
    }

    // TEST_CASE_ID: TASK_READ_001 - Get user tasks
    @Test
    void testGetUserTasks_ReturnsTaskList() {
        List<Task> tasks = List.of(testTask);
        when(taskRepository.findByUser(testUser)).thenReturn(tasks);

        List<TaskDTO> result = taskService.getUserTasks(testUser);

        assertEquals(1, result.size());
        assertEquals("Test Task", result.get(0).getTitle());
        verify(taskRepository, times(1)).findByUser(testUser);
    }

    // TEST_CASE_ID: TASK_UPDATE_001 - Update task status
    @Test
    void testUpdateTask_WithValidData_UpdatesTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        Optional<TaskDTO> result = taskService.updateTask(1L, "Updated Title", "Updated Description", true);

        assertTrue(result.isPresent());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    // TEST_CASE_ID: TASK_UPDATE_001 - Update task with non-existent ID
    @Test
    void testUpdateTask_WithInvalidId_ReturnsEmpty() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<TaskDTO> result = taskService.updateTask(999L, "Title", "Description", false);

        assertTrue(result.isEmpty());
        verify(taskRepository, never()).save(any(Task.class));
    }

    // TEST_CASE_ID: TASK_DELETE_001 - Delete task successfully
    @Test
    void testDeleteTask_WithValidId_DeletesTask() {
        when(taskRepository.existsById(1L)).thenReturn(true);

        boolean result = taskService.deleteTask(1L);

        assertTrue(result);
        verify(taskRepository, times(1)).deleteById(1L);
    }

    // TEST_CASE_ID: TASK_DELETE_001 - Delete task with non-existent ID
    @Test
    void testDeleteTask_WithInvalidId_ReturnsFalse() {
        when(taskRepository.existsById(999L)).thenReturn(false);

        boolean result = taskService.deleteTask(999L);

        assertFalse(result);
        verify(taskRepository, never()).deleteById(any());
    }

    // TEST_CASE_ID: TASK_READ_001 - Get completed tasks
    @Test
    void testGetCompletedTasks_ReturnsCompletedTasks() {
        Task completedTask = Task.builder()
                .id(1L)
                .user(testUser)
                .title("Completed Task")
                .completed(true)
                .build();

        when(taskRepository.findByUserAndCompleted(testUser, true)).thenReturn(List.of(completedTask));

        List<TaskDTO> result = taskService.getCompletedTasks(testUser);

        assertEquals(1, result.size());
        assertTrue(result.get(0).getCompleted());
    }

    // TEST_CASE_ID: TASK_READ_001 - Get incomplete tasks
    @Test
    void testGetIncompleteTasks_ReturnsIncompleteTasks() {
        when(taskRepository.findByUserAndCompleted(testUser, false)).thenReturn(List.of(testTask));

        List<TaskDTO> result = taskService.getIncompleteTasks(testUser);

        assertEquals(1, result.size());
        assertFalse(result.get(0).getCompleted());
    }
}
