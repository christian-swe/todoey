package com.todoey.model;

import com.todoey.model.enums.Priority;
import com.todoey.model.enums.Status;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * BaseTask — abstract parent class for all task types.
 *
 * OOP Design:
 *   Encapsulation  : All fields are private; accessed only via getters/setters.
 *   Inheritance    : PersonalTask and WorkTask extend this class.
 *   Polymorphism   : getTaskType(), getDisplayLabel(), getReportCategory() are
 *                    abstract — each subclass provides its own implementation.
 *                    Calling these through a List<BaseTask> reference demonstrates
 *                    runtime polymorphism in the service and report layers.
 *
 * JPA Strategy: SINGLE_TABLE — all task types stored in one 'tasks' table.
 * The 'task_type' column is the discriminator that identifies the subclass.
 */
@Entity
@Table(name = "tasks")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "task_type", discriminatorType = DiscriminatorType.STRING)
public abstract class BaseTask {

    // -------------------------------------------------------------------------
    // Fields (private — encapsulation)
    // -------------------------------------------------------------------------

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must be 100 characters or less")
    @Column(nullable = false)
    private String title;

    @Size(max = 500, message = "Description must be 500 characters or less")
    private String description;

    @NotNull(message = "Due date is required")
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @NotNull(message = "Priority is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    private String category;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @Column(name = "updated_date", nullable = false)
    private LocalDateTime updatedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // -------------------------------------------------------------------------
    // Lifecycle hooks — set timestamps automatically
    // -------------------------------------------------------------------------

    @PrePersist
    protected void onCreate() {
        this.createdDate = LocalDateTime.now();
        this.updatedDate = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedDate = LocalDateTime.now();
    }

    // -------------------------------------------------------------------------
    // Abstract polymorphic methods
    // Each subclass MUST override these. The report and service layers call
    // these through BaseTask references, producing different output per type.
    // -------------------------------------------------------------------------

    /**
     * Returns the human-readable task type label.
     * PersonalTask → "Personal"
     * WorkTask     → "Work"
     */
    public abstract String getTaskType();

    /**
     * Returns a display label combining type and title.
     * PersonalTask → "Personal - {title}"
     * WorkTask     → "Work - {title}"
     */
    public abstract String getDisplayLabel();

    /**
     * Returns the report category string used in the Task Status Report.
     * PersonalTask → "Personal Task"
     * WorkTask     → "Work Task"
     */
    public abstract String getReportCategory();

    // -------------------------------------------------------------------------
    // Getters and Setters (encapsulation)
    // -------------------------------------------------------------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public LocalDateTime getUpdatedDate() { return updatedDate; }
    public void setUpdatedDate(LocalDateTime updatedDate) { this.updatedDate = updatedDate; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
