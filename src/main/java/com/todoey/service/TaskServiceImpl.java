package com.todoey.service;

import com.todoey.dto.TaskForm;
import com.todoey.model.BaseTask;
import com.todoey.model.PersonalTask;
import com.todoey.model.User;
import com.todoey.model.WorkTask;
import com.todoey.model.enums.Priority;
import com.todoey.model.enums.Status;
import com.todoey.repository.TaskRepository;
import com.todoey.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * TaskServiceImpl — implements TaskService business logic.
 *
 * Polymorphism in action:
 *   searchTasks() calls task.getTaskType() on each BaseTask in the list.
 *   The JVM resolves this to PersonalTask.getTaskType() or WorkTask.getTaskType()
 *   at runtime — this is runtime polymorphism demonstrated in production code.
 *
 *   getTasksForReport() returns List<BaseTask> — the report template calls
 *   getTaskType() and getReportCategory() through BaseTask references.
 */
@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Autowired
    public TaskServiceImpl(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    /**
     * Creates a PersonalTask or WorkTask from the form data.
     * The subclass is chosen based on TaskForm.taskType.
     */
    @Override
    public void createTask(TaskForm form, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        BaseTask task;

        if ("PERSONAL".equalsIgnoreCase(form.getTaskType())) {
            PersonalTask pt = new PersonalTask();
            pt.setReminderNote(form.getReminderNote());
            task = pt;
        } else {
            WorkTask wt = new WorkTask();
            wt.setProjectName(form.getProjectName());
            task = wt;
        }

        // Set common fields from BaseTask
        task.setTitle(form.getTitle());
        task.setDescription(form.getDescription());
        task.setDueDate(form.getDueDate());
        task.setPriority(form.getPriority());
        task.setStatus(form.getStatus());
        task.setCategory(form.getCategory());
        task.setUser(user);

        taskRepository.save(task);
    }

    /**
     * Updates an existing task. Task type is preserved (cannot be changed).
     */
    @Override
    public void updateTask(Long id, TaskForm form, User user) {
        BaseTask task = taskRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Task not found or access denied."));

        // Update common fields
        task.setTitle(form.getTitle());
        task.setDescription(form.getDescription());
        task.setDueDate(form.getDueDate());
        task.setPriority(form.getPriority());
        task.setStatus(form.getStatus());
        task.setCategory(form.getCategory());

        // Update subclass-specific field based on actual runtime type
        if (task instanceof PersonalTask pt) {
            pt.setReminderNote(form.getReminderNote());
        } else if (task instanceof WorkTask wt) {
            wt.setProjectName(form.getProjectName());
        }

        taskRepository.save(task);
    }

    @Override
    public void deleteTask(Long id, User user) {
        BaseTask task = taskRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Task not found or access denied."));
        taskRepository.delete(task);
    }

    @Override
    public List<BaseTask> getAllTasksForUser(User user) {
        return taskRepository.findByUser(user);
    }

    @Override
    public BaseTask getTaskByIdAndUser(Long id, User user) {
        return taskRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Task not found or access denied."));
    }

    /**
     * Searches tasks using optional filters. All filters are case-insensitive
     * and support partial matches for text fields.
     *
     * The taskType filter calls task.getTaskType() on each BaseTask — this is
     * runtime polymorphism: PersonalTask returns "Personal", WorkTask returns "Work".
     */
    @Override
    public List<BaseTask> searchTasks(User user, String title, String status,
                                      String priority, String category, String taskType) {
        List<BaseTask> tasks = taskRepository.findByUser(user);

        return tasks.stream()
                .filter(t -> isBlank(title) ||
                             t.getTitle().toLowerCase().contains(title.toLowerCase()))
                .filter(t -> isBlank(status) ||
                             t.getStatus().name().equalsIgnoreCase(status))
                .filter(t -> isBlank(priority) ||
                             t.getPriority().name().equalsIgnoreCase(priority))
                .filter(t -> isBlank(category) ||
                             (t.getCategory() != null &&
                              t.getCategory().toLowerCase().contains(category.toLowerCase())))
                // Polymorphic call — resolves to PersonalTask or WorkTask at runtime
                .filter(t -> isBlank(taskType) ||
                             t.getTaskType().equalsIgnoreCase(taskType))
                .collect(Collectors.toList());
    }

    /**
     * Returns all tasks for the report. The report template calls getTaskType()
     * and getReportCategory() through BaseTask references — runtime polymorphism.
     */
    @Override
    public List<BaseTask> getTasksForReport(User user) {
        return taskRepository.findByUser(user);
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
