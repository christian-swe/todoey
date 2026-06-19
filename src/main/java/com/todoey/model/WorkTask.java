package com.todoey.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Size;

/**
 * WorkTask — subclass of BaseTask for work-related tasks.
 *
 * Inheritance: extends BaseTask (SINGLE_TABLE, discriminator value = "WORK").
 * Polymorphism: overrides getTaskType(), getDisplayLabel(), getReportCategory()
 *               to return work-task-specific values.
 * Encapsulation: projectName field is private with getter/setter.
 *
 * The task_type discriminator column in the database will contain "WORK"
 * for all rows that represent WorkTask instances.
 */
@Entity
@DiscriminatorValue("WORK")
public class WorkTask extends BaseTask {

    // -------------------------------------------------------------------------
    // WorkTask-specific field (private — encapsulation)
    // -------------------------------------------------------------------------

    @Size(max = 100, message = "Project name must be 100 characters or less")
    @Column(name = "project_name")
    private String projectName;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    public WorkTask() {}

    // -------------------------------------------------------------------------
    // Polymorphic method overrides
    // -------------------------------------------------------------------------

    /**
     * Returns "Work" — identifies this task as a work task.
     * Called via BaseTask reference in report and service layers.
     */
    @Override
    public String getTaskType() {
        return "Work";
    }

    /**
     * Returns a display label in the format "Work - {title}".
     * Used in the dashboard table to show task type alongside the title.
     */
    @Override
    public String getDisplayLabel() {
        return "Work - " + getTitle();
    }

    /**
     * Returns "Work Task" — used in the Task Status Report category column.
     */
    @Override
    public String getReportCategory() {
        return "Work Task";
    }

    // -------------------------------------------------------------------------
    // Getters and Setters (encapsulation)
    // -------------------------------------------------------------------------

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
}
