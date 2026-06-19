package com.todoey.service;

import com.todoey.dto.TaskForm;
import com.todoey.model.BaseTask;
import com.todoey.model.User;

import java.util.List;

/**
 * TaskService interface — defines all task management operations.
 * Implemented by TaskServiceImpl.
 */
public interface TaskService {

    /**
     * Creates a new task (PersonalTask or WorkTask) from the form data.
     * Task type is determined by TaskForm.taskType.
     */
    void createTask(TaskForm form, String username);

    /**
     * Updates an existing task with new values from the form.
     * Task type cannot be changed after creation.
     */
    void updateTask(Long id, TaskForm form, User user);

    /**
     * Deletes a task by ID. Verifies the task belongs to the user before deleting.
     */
    void deleteTask(Long id, User user);

    /**
     * Returns all tasks for the given user.
     */
    List<BaseTask> getAllTasksForUser(User user);

    /**
     * Returns a single task by ID. Verifies user ownership.
     */
    BaseTask getTaskByIdAndUser(Long id, User user);

    /**
     * Searches tasks for a user using optional filter parameters.
     * Filtering is performed in the service layer using polymorphic getTaskType()
     * for task type filtering — demonstrating runtime polymorphism.
     */
    List<BaseTask> searchTasks(User user, String title, String status,
                               String priority, String category, String taskType);

    /**
     * Returns all tasks for the user for the report page.
     * The report iterates List<BaseTask> and calls getTaskType() and
     * getReportCategory() — demonstrating polymorphism at runtime.
     */
    List<BaseTask> getTasksForReport(User user);
}
