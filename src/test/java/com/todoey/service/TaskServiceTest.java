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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * TaskServiceTest — unit tests for TaskServiceImpl using Mockito.
 * Repositories are mocked; no database connection required.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@todoey.com");
        testUser.setPassword("encoded_password");
        testUser.setRole("ROLE_USER");
    }

    // -------------------------------------------------------------------------
    // createTask
    // -------------------------------------------------------------------------

    @Test
    void createTask_personal_savesPersonalTask() {
        TaskForm form = new TaskForm();
        form.setTaskType("PERSONAL");
        form.setTitle("Buy groceries");
        form.setDueDate(LocalDate.now().plusDays(2));
        form.setPriority(Priority.HIGH);
        form.setStatus(Status.TO_DO);
        form.setReminderNote("Check fridge first");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        taskService.createTask(form, "testuser");

        verify(taskRepository, times(1)).save(any(PersonalTask.class));
    }

    @Test
    void createTask_work_savesWorkTask() {
        TaskForm form = new TaskForm();
        form.setTaskType("WORK");
        form.setTitle("Q2 Report");
        form.setDueDate(LocalDate.now().plusDays(5));
        form.setPriority(Priority.HIGH);
        form.setStatus(Status.IN_PROGRESS);
        form.setProjectName("Analytics");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        taskService.createTask(form, "testuser");

        verify(taskRepository, times(1)).save(any(WorkTask.class));
    }

    // -------------------------------------------------------------------------
    // getAllTasksForUser
    // -------------------------------------------------------------------------

    @Test
    void getAllTasksForUser_returnsOnlyUserTasks() {
        PersonalTask p = new PersonalTask();
        p.setTitle("Personal task");
        p.setUser(testUser);

        WorkTask w = new WorkTask();
        w.setTitle("Work task");
        w.setUser(testUser);

        when(taskRepository.findByUser(testUser)).thenReturn(List.of(p, w));

        List<BaseTask> result = taskService.getAllTasksForUser(testUser);

        assertEquals(2, result.size());
        verify(taskRepository, times(1)).findByUser(testUser);
    }

    // -------------------------------------------------------------------------
    // searchTasks — filters
    // -------------------------------------------------------------------------

    @Test
    void searchTasks_byTitle_returnsMatchingTasks() {
        PersonalTask p = new PersonalTask();
        p.setTitle("Buy groceries");
        p.setStatus(Status.TO_DO);
        p.setPriority(Priority.HIGH);
        p.setUser(testUser);

        WorkTask w = new WorkTask();
        w.setTitle("Team meeting");
        w.setStatus(Status.IN_PROGRESS);
        w.setPriority(Priority.LOW);
        w.setUser(testUser);

        when(taskRepository.findByUser(testUser)).thenReturn(List.of(p, w));

        List<BaseTask> result = taskService.searchTasks(testUser, "groceries", null, null, null, null);

        assertEquals(1, result.size());
        assertEquals("Buy groceries", result.get(0).getTitle());
    }

    @Test
    void searchTasks_byStatus_returnsMatchingTasks() {
        PersonalTask p = new PersonalTask();
        p.setTitle("Completed task");
        p.setStatus(Status.COMPLETED);
        p.setPriority(Priority.MEDIUM);
        p.setUser(testUser);

        WorkTask w = new WorkTask();
        w.setTitle("In progress task");
        w.setStatus(Status.IN_PROGRESS);
        w.setPriority(Priority.HIGH);
        w.setUser(testUser);

        when(taskRepository.findByUser(testUser)).thenReturn(List.of(p, w));

        List<BaseTask> result = taskService.searchTasks(testUser, null, "COMPLETED", null, null, null);

        assertEquals(1, result.size());
        assertEquals(Status.COMPLETED, result.get(0).getStatus());
    }

    @Test
    void searchTasks_byTaskType_usesPolymorphism() {
        // This test verifies that filtering by task type calls getTaskType()
        // polymorphically on each BaseTask in the list.
        PersonalTask p = new PersonalTask();
        p.setTitle("Personal task");
        p.setStatus(Status.TO_DO);
        p.setPriority(Priority.LOW);
        p.setUser(testUser);

        WorkTask w = new WorkTask();
        w.setTitle("Work task");
        w.setStatus(Status.TO_DO);
        w.setPriority(Priority.LOW);
        w.setUser(testUser);

        when(taskRepository.findByUser(testUser)).thenReturn(List.of(p, w));

        List<BaseTask> result = taskService.searchTasks(testUser, null, null, null, null, "Personal");

        assertEquals(1, result.size());
        assertEquals("Personal", result.get(0).getTaskType()); // polymorphic call
    }

    // -------------------------------------------------------------------------
    // deleteTask
    // -------------------------------------------------------------------------

    @Test
    void deleteTask_deletesExistingTask() {
        PersonalTask p = new PersonalTask();
        p.setId(1L);
        p.setUser(testUser);

        when(taskRepository.findByIdAndUser(1L, testUser)).thenReturn(Optional.of(p));

        taskService.deleteTask(1L, testUser);

        verify(taskRepository, times(1)).delete(p);
    }

    @Test
    void deleteTask_throwsException_whenTaskNotFound() {
        when(taskRepository.findByIdAndUser(99L, testUser)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> taskService.deleteTask(99L, testUser));
    }
}
