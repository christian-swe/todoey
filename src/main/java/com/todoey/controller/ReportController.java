package com.todoey.controller;

import com.todoey.model.BaseTask;
import com.todoey.model.User;
import com.todoey.service.TaskService;
import com.todoey.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ReportController — generates the Task Status Report.
 *
 * The report satisfies all D424 rubric requirements:
 *   - Report title (rendered in report.html)
 *   - Date/time stamp (server-generated LocalDateTime)
 *   - Multiple columns: Title, Task Type, Status, Priority, Due Date, Category
 *   - Multiple rows: all tasks for the authenticated user
 *
 * Polymorphism demonstrated:
 *   getTasksForReport() returns List<BaseTask>. The Thymeleaf template calls
 *   task.getTaskType() and task.getReportCategory() through BaseTask references.
 *   The JVM resolves each call to PersonalTask or WorkTask at runtime.
 */
@Controller
public class ReportController {

    private final TaskService taskService;
    private final UserService userService;

    @Autowired
    public ReportController(TaskService taskService, UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    @GetMapping("/report")
    public String report(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());

        // Fetch all tasks — polymorphic calls happen in the template
        List<BaseTask> tasks = taskService.getTasksForReport(user);

        model.addAttribute("tasks",         tasks);
        model.addAttribute("reportTitle",   "Task Status Report");
        model.addAttribute("generatedAt",   LocalDateTime.now()); // server-generated timestamp
        model.addAttribute("username",      user.getUsername());

        return "report/report";
    }
}
