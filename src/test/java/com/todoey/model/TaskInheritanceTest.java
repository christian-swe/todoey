package com.todoey.model;

import com.todoey.model.enums.Priority;
import com.todoey.model.enums.Status;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TaskInheritanceTest — verifies OOP design: inheritance, polymorphism, encapsulation.
 *
 * These tests explicitly demonstrate the D424 OOP requirements:
 *   1. Inheritance    : PersonalTask and WorkTask are instances of BaseTask.
 *   2. Polymorphism   : getTaskType(), getDisplayLabel(), getReportCategory() return
 *                       different values per subclass when called through BaseTask reference.
 *   3. Encapsulation  : Fields are private and accessed via getters/setters.
 *
 * These are pure unit tests — no Spring context required.
 */
class TaskInheritanceTest {

    // -------------------------------------------------------------------------
    // Inheritance tests
    // -------------------------------------------------------------------------

    @Test
    void personalTask_isInstanceOf_BaseTask() {
        PersonalTask pt = new PersonalTask();
        assertInstanceOf(BaseTask.class, pt,
                "PersonalTask must extend BaseTask (inheritance)");
    }

    @Test
    void workTask_isInstanceOf_BaseTask() {
        WorkTask wt = new WorkTask();
        assertInstanceOf(BaseTask.class, wt,
                "WorkTask must extend BaseTask (inheritance)");
    }

    // -------------------------------------------------------------------------
    // Polymorphism — getTaskType()
    // -------------------------------------------------------------------------

    @Test
    void personalTask_getTaskType_returnsPersonal() {
        BaseTask task = new PersonalTask(); // reference is BaseTask
        assertEquals("Personal", task.getTaskType(),
                "getTaskType() via BaseTask reference must return 'Personal' for PersonalTask");
    }

    @Test
    void workTask_getTaskType_returnsWork() {
        BaseTask task = new WorkTask(); // reference is BaseTask
        assertEquals("Work", task.getTaskType(),
                "getTaskType() via BaseTask reference must return 'Work' for WorkTask");
    }

    @Test
    void polymorphism_getTaskType_throughBaseTaskList() {
        // This is runtime polymorphism: List<BaseTask> holds both subclass types.
        // The JVM resolves getTaskType() to the correct subclass at runtime.
        List<BaseTask> tasks = new ArrayList<>();
        tasks.add(new PersonalTask());
        tasks.add(new WorkTask());

        List<String> types = tasks.stream()
                .map(BaseTask::getTaskType)
                .toList();

        assertEquals("Personal", types.get(0),
                "First item (PersonalTask) must return 'Personal' via polymorphism");
        assertEquals("Work", types.get(1),
                "Second item (WorkTask) must return 'Work' via polymorphism");
    }

    // -------------------------------------------------------------------------
    // Polymorphism — getDisplayLabel()
    // -------------------------------------------------------------------------

    @Test
    void personalTask_getDisplayLabel_includesPersonalPrefix() {
        PersonalTask pt = new PersonalTask();
        pt.setTitle("Buy groceries");
        assertEquals("Personal - Buy groceries", pt.getDisplayLabel());
    }

    @Test
    void workTask_getDisplayLabel_includesWorkPrefix() {
        WorkTask wt = new WorkTask();
        wt.setTitle("Team meeting");
        assertEquals("Work - Team meeting", wt.getDisplayLabel());
    }

    // -------------------------------------------------------------------------
    // Polymorphism — getReportCategory()
    // -------------------------------------------------------------------------

    @Test
    void personalTask_getReportCategory_returnsPersonalTask() {
        BaseTask task = new PersonalTask();
        assertEquals("Personal Task", task.getReportCategory());
    }

    @Test
    void workTask_getReportCategory_returnsWorkTask() {
        BaseTask task = new WorkTask();
        assertEquals("Work Task", task.getReportCategory());
    }

    // -------------------------------------------------------------------------
    // Encapsulation — fields accessed via getters/setters only
    // -------------------------------------------------------------------------

    @Test
    void encapsulation_baseTask_fieldsSetAndGetCorrectly() {
        PersonalTask pt = new PersonalTask();
        pt.setTitle("Test title");
        pt.setPriority(Priority.HIGH);
        pt.setStatus(Status.TO_DO);
        pt.setDueDate(LocalDate.now().plusDays(3));
        pt.setCategory("Personal");
        pt.setReminderNote("Test reminder");

        assertEquals("Test title",      pt.getTitle());
        assertEquals(Priority.HIGH,     pt.getPriority());
        assertEquals(Status.TO_DO,      pt.getStatus());
        assertEquals("Personal",        pt.getCategory());
        assertEquals("Test reminder",   pt.getReminderNote());
    }

    @Test
    void encapsulation_workTask_fieldsSetAndGetCorrectly() {
        WorkTask wt = new WorkTask();
        wt.setTitle("Q2 Report");
        wt.setPriority(Priority.MEDIUM);
        wt.setStatus(Status.IN_PROGRESS);
        wt.setDueDate(LocalDate.now().plusDays(7));
        wt.setProjectName("Analytics");

        assertEquals("Q2 Report",   wt.getTitle());
        assertEquals(Priority.MEDIUM, wt.getPriority());
        assertEquals(Status.IN_PROGRESS, wt.getStatus());
        assertEquals("Analytics",   wt.getProjectName());
    }

    // -------------------------------------------------------------------------
    // Subclass-specific fields
    // -------------------------------------------------------------------------

    @Test
    void personalTask_hasReminderNote_field() {
        PersonalTask pt = new PersonalTask();
        pt.setReminderNote("Check calendar");
        assertEquals("Check calendar", pt.getReminderNote());
    }

    @Test
    void workTask_hasProjectName_field() {
        WorkTask wt = new WorkTask();
        wt.setProjectName("Sprint 5");
        assertEquals("Sprint 5", wt.getProjectName());
    }
}
