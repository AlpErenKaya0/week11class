package com.example.week11class.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.week11class.dto.TaskDTO;
import com.example.week11class.model.Task;
import com.example.week11class.model.User;
import com.example.week11class.repository.TaskRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TaskService {
    private final TaskRepository taskRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // TEST_CASE_ID: TASK_CREATE_001 - Create new task for user
    public Optional<TaskDTO> createTask(User user, String title, String description) {
        if (user == null || title == null || title.trim().isEmpty()) {
            log.warn("Invalid task creation parameters");
            return Optional.empty();
        }

        if (title.length() > 200) {
            log.warn("Task title exceeds character limit");
            return Optional.empty();
        }

        Task task = Task.builder()
                .user(user)
                .title(title)
                .description(description)
                .completed(false)
                .build();

        Task savedTask = taskRepository.save(task);
        log.info("Task created successfully for user: {}", user.getUsername());
        
        return Optional.of(convertToDTO(savedTask));
    }

    // TEST_CASE_ID: TASK_READ_001 - Get all tasks for user
    public List<TaskDTO> getUserTasks(User user) {
        List<Task> tasks = taskRepository.findByUser(user);
        return tasks.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // TEST_CASE_ID: TASK_UPDATE_001 - Update task status
    public Optional<TaskDTO> updateTask(Long taskId, String title, String description, Boolean completed) {
        Optional<Task> taskOptional = taskRepository.findById(taskId);
        
        if (taskOptional.isEmpty()) {
            log.warn("Task not found: {}", taskId);
            return Optional.empty();
        }

        Task task = taskOptional.get();
        if (title != null && !title.trim().isEmpty()) {
            task.setTitle(title);
        }
        if (description != null) {
            task.setDescription(description);
        }
        if (completed != null) {
            task.setCompleted(completed);
        }

        Task updatedTask = taskRepository.save(task);
        log.info("Task updated: {}", taskId);
        
        return Optional.of(convertToDTO(updatedTask));
    }

    // TEST_CASE_ID: TASK_DELETE_001 - Delete task
    public boolean deleteTask(Long taskId) {
        if (!taskRepository.existsById(taskId)) {
            log.warn("Task not found for deletion: {}", taskId);
            return false;
        }
        
        taskRepository.deleteById(taskId);
        log.info("Task deleted: {}", taskId);
        return true;
    }

    public List<TaskDTO> getCompletedTasks(User user) {
        List<Task> tasks = taskRepository.findByUserAndCompleted(user, true);
        return tasks.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<TaskDTO> getIncompleteTasks(User user) {
        List<Task> tasks = taskRepository.findByUserAndCompleted(user, false);
        return tasks.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private TaskDTO convertToDTO(Task task) {
        return TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .completed(task.getCompleted())
                .build();
    }
}
