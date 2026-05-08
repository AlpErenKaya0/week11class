package com.example.week11class.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.week11class.client.ExternalApiClient;
import com.example.week11class.dto.TaskDTO;
import com.example.week11class.model.User;
import com.example.week11class.service.TaskService;
import com.example.week11class.service.UserService;

import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/dashboard")
public class DashboardController {
    private final TaskService taskService;
    private final UserService userService;
    private final ExternalApiClient apiClient;

    @Autowired
    public DashboardController(TaskService taskService, UserService userService, ExternalApiClient apiClient) {
        this.taskService = taskService;
        this.userService = userService;
        this.apiClient = apiClient;
    }

    // TEST_CASE_ID: DASHBOARD_DISPLAY_001 - Display main dashboard
    @GetMapping
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            return "redirect:/auth/login";
        }

        // Refresh user from DB to get latest data
        user = userService.getUserById(user.getId()).orElse(user);
        session.setAttribute("user", user);

        List<TaskDTO> allTasks = taskService.getUserTasks(user);
        List<TaskDTO> completedTasks = taskService.getCompletedTasks(user);
        List<TaskDTO> incompleteTasks = taskService.getIncompleteTasks(user);

        model.addAttribute("user", user);
        model.addAttribute("allTasks", allTasks);
        model.addAttribute("completedTasks", completedTasks);
        model.addAttribute("incompleteTasks", incompleteTasks);
        model.addAttribute("taskCount", allTasks.size());
        model.addAttribute("completedCount", completedTasks.size());

        return "dashboard";
    }

    // TEST_CASE_ID: TASK_CREATE_001 - Create new task
    @PostMapping("/task/create")
    public String createTask(@RequestParam String title,
                            @RequestParam(required = false) String description,
                            HttpSession session,
                            Model model) {
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            return "redirect:/auth/login";
        }

        var result = taskService.createTask(user, title, description);
        
        if (result.isPresent()) {
            log.info("Task created successfully");
        } else {
            model.addAttribute("error", "Failed to create task. Title must be between 1 and 200 characters.");
        }

        return "redirect:/dashboard";
    }

    // TEST_CASE_ID: TASK_UPDATE_001 - Update task completion status
    @PostMapping("/task/{id}/toggle")
    public String toggleTask(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            return "redirect:/auth/login";
        }

        taskService.updateTask(id, null, null, null).ifPresent(taskDTO -> {
            log.info("Task toggled: {}", id);
        });

        return "redirect:/dashboard";
    }

    // TEST_CASE_ID: TASK_DELETE_001 - Delete task
    @PostMapping("/task/{id}/delete")
    public String deleteTask(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            return "redirect:/auth/login";
        }

        boolean deleted = taskService.deleteTask(id);
        if (deleted) {
            log.info("Task deleted: {}", id);
        }

        return "redirect:/dashboard";
    }

    // TEST_CASE_ID: API_INTEGRATION_001 - Display external API data
    @GetMapping("/api-data")
    public String apiDataPage(Model model) {
        List<ExternalApiClient.GithubUser> users = userService.getExternalApiData();
        model.addAttribute("githubUsers", users);
        return "api-data";
    }

    // TEST_CASE_ID: API_INTEGRATION_001 - API endpoint for external data
    @GetMapping("/api/external-data")
    @ResponseBody
    public List<ExternalApiClient.GithubUser> getExternalData() {
        return userService.getExternalApiData();
    }
}
