package com.todoey.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Size;

/**
 * PersonalTask — subclass of BaseTask for personal tasks.
 *
 * Inheritance: extends BaseTask (SINGLE_TABLE, discriminator value = "PERSONAL").
 * Polymorphism: overrides getTaskType(), getDisplayLabel(), getReportCategory()
 *               to return personal-task-specific values.
 * Encapsulation: reminderNote field is private with getter/setter.
 *
 * The task_type discriminator column in the database will contain "PERSONAL"
 * for all rows that represent PersonalTask instances.
 */
@Entity
@DiscriminatorValue("PERSONAL")
public class PersonalTask extends BaseTask {

    // -------------------------------------------------------------------------
    // PersonalTask-specific field (private — encapsulation)
    // -------------------------------------------------------------------------

    @Size(max = 255, message = "Reminder note must be 255 characters or less")
    @Column(name = "reminder_note")
    private String reminderNote;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    public PersonalTask() {}

    // -------------------------------------------------------------------------
    // Polymorphic method overrides
    // -------------------------------------------------------------------------

    /**
     * Returns "Personal" — identifies this task as a personal task.
     * Called via BaseTask reference in report and service layers.
     */
    @Override
    public String getTaskType() {
        return "Personal";
    }

    /**
     * Returns a display label in the format "Personal - {title}".
     * Used in the dashboard table to show task type alongside the title.
     */
    @Override
    public String getDisplayLabel() {
        return "Personal - " + getTitle();
    }

    /**
     * Returns "Personal Task" — used in the Task Status Report category column.
     */
    @Override
    public String getReportCategory() {
        return "Personal Task";
    }

    // -------------------------------------------------------------------------
    // Getters and Setters (encapsulation)
    // -------------------------------------------------------------------------

    public String getReminderNote() { return reminderNote; }
    public void setReminderNote(String reminderNote) { this.reminderNote = reminderNote; }
}
