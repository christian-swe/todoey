package com.todoey.controller;

import com.todoey.dto.TaskForm;
import com.todoey.model.BaseTask;
import com.todoey.model.PersonalTask;
import com.todoey.model.User;
import com.todoey.model.WorkTask;
import com.todoey.model.enums.Priority;
import com.todoey.model.enums.Status;
import com.todoey.service.TaskService;
import com.todoey.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * TaskController — handles all task CRUD operations and search.
 *
 * All endpoints are protected by Spring Security (see SecurityConfig).
 * Every data access call passes the authenticated user, ensuring users
 * can only see and modify their own tasks (user isolation).
 */
@Controller
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;
    private final UserService userService;

    @Autowired
    public TaskController(TaskService taskService, UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    // -------------------------------------------------------------------------
    // Dashboard — list + search
    // -------------------------------------------------------------------------

    /**
     * GET /tasks — displays the dashboard with all tasks.
     * If search parameters are provided, filters the list accordingly.
     * Search uses polymorphic getTaskType() in the service layer.
     */
    @GetMapping
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails,
                            @RequestParam(required = false) String title,
                            @RequestParam(required = false) String status,
                            @RequestParam(required = false) String priority,
                            @RequestParam(required = false) String category,
                            @RequestParam(required = false) String taskType,
                            Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        List<BaseTask> tasks = taskService.searchTasks(user, title, status, priority, category, taskType);

        model.addAttribute("tasks", tasks);
        model.addAttribute("statuses", Status.values());
        model.addAttribute("priorities", Priority.values());
        // Repopulate search form fields
        model.addAttribute("searchTitle",    title);
        model.addAttribute("searchStatus",   status);
        model.addAttribute("searchPriority", priority);
        model.addAttribute("searchCategory", category);
        model.addAttribute("searchTaskType", taskType);

        return "tasks/dashboard";
    }

    // -------------------------------------------------------------------------
    // Create Task
    // -------------------------------------------------------------------------

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("taskForm", new TaskForm());
        model.addAttribute("statuses",   Status.values());
        model.addAttribute("priorities", Priority.values());
        return "tasks/create";
    }

    @PostMapping("/new")
    public String createTask(@Valid @ModelAttribute("taskForm") TaskForm taskForm,
                             BindingResult result,
                             @AuthenticationPrincipal UserDetails userDetails,
                             Model model) {
        if (result.hasErrors()) {
            model.addAttribute("statuses",   Status.values());
            model.addAttribute("priorities", Priority.values());
            return "tasks/create";
        }
        taskService.createTask(taskForm, userDetails.getUsername());
        return "redirect:/tasks";
    }

    // -------------------------------------------------------------------------
    // View / Edit Task
    // -------------------------------------------------------------------------

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails userDetails,
                           Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        BaseTask task = taskService.getTaskByIdAndUser(id, user);

        // Populate TaskForm from existing task
        TaskForm form = new TaskForm();
        form.setTitle(task.getTitle());
        form.setDescription(task.getDescription());
        form.setDueDate(task.getDueDate());
        form.setPriority(task.getPriority());
        form.setStatus(task.getStatus());
        form.setCategory(task.getCategory());

        if (task instanceof PersonalTask pt) {
            form.setTaskType("PERSONAL");
            form.setReminderNote(pt.getReminderNote());
        } else if (task instanceof WorkTask wt) {
            form.setTaskType("WORK");
            form.setProjectName(wt.getProjectName());
        }

        model.addAttribute("taskForm", form);
        model.addAttribute("taskId",    id);
        model.addAttribute("statuses",   Status.values());
        model.addAttribute("priorities", Priority.values());
        return "tasks/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateTask(@PathVariable Long id,
                             @Valid @ModelAttribute("taskForm") TaskForm taskForm,
                             BindingResult result,
                             @AuthenticationPrincipal UserDetails userDetails,
                             Model model) {
        if (result.hasErrors()) {
            model.addAttribute("taskId",    id);
            model.addAttribute("statuses",   Status.values());
            model.addAttribute("priorities", Priority.values());
            return "tasks/edit";
        }
        User user = userService.findByUsername(userDetails.getUsername());
        taskService.updateTask(id, taskForm, user);
        return "redirect:/tasks";
    }

    // -------------------------------------------------------------------------
    // Delete Task
    // -------------------------------------------------------------------------

    @PostMapping("/{id}/delete")
    public String deleteTask(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails userDetails,
                             RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        taskService.deleteTask(id, user);
        redirectAttributes.addFlashAttribute("successMessage", "Task deleted.");
        return "redirect:/tasks";
    }
}
