package com.todoey.dto;

import com.todoey.model.enums.Priority;
import com.todoey.model.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * TaskForm — Data Transfer Object used for task create and edit forms.
 *
 * Because BaseTask is abstract and cannot be directly bound by Spring MVC,
 * this flat DTO collects all fields from the form. The service layer converts
 * it into either a PersonalTask or WorkTask based on the taskType field.
 */
public class TaskForm {

    @NotBlank(message = "Task type is required")
    private String taskType; // "PERSONAL" or "WORK"

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must be 100 characters or less")
    private String title;

    @Size(max = 500, message = "Description must be 500 characters or less")
    private String description;

    @NotNull(message = "Due date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate;

    @NotNull(message = "Priority is required")
    private Priority priority;

    @NotNull(message = "Status is required")
    private Status status;

    private String category;

    // PersonalTask-specific (nullable for WorkTask)
    @Size(max = 255, message = "Reminder note must be 255 characters or less")
    private String reminderNote;

    // WorkTask-specific (nullable for PersonalTask)
    @Size(max = 100, message = "Project name must be 100 characters or less")
    private String projectName;

    // -------------------------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------------------------

    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getReminderNote() { return reminderNote; }
    public void setReminderNote(String reminderNote) { this.reminderNote = reminderNote; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
}
