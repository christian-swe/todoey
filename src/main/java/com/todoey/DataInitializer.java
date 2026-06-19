package com.todoey;

import com.todoey.model.PersonalTask;
import com.todoey.model.User;
import com.todoey.model.WorkTask;
import com.todoey.model.enums.Priority;
import com.todoey.model.enums.Status;
import com.todoey.repository.TaskRepository;
import com.todoey.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * DataInitializer — seeds the database with a demo user and sample tasks on startup.
 *
 * Only runs if no users exist (safe to deploy to a fresh database).
 * Seeds 6 tasks (3 PersonalTask, 3 WorkTask) with varied status and priority
 * so search queries, the report, and Panopto demo screenshots all show multiple rows.
 *
 * Demo credentials: username=demo, password=Demo1234!
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(UserRepository userRepository,
                           TaskRepository taskRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // Database already has data — do not re-seed
        }

        // Create demo user
        User demo = new User();
        demo.setUsername("demo");
        demo.setEmail("demo@todoey.com");
        demo.setPassword(passwordEncoder.encode("Demo1234!"));
        demo.setRole("ROLE_USER");
        userRepository.save(demo);

        // --- PersonalTask seeds ---

        PersonalTask task1 = new PersonalTask();
        task1.setTitle("Buy groceries");
        task1.setDescription("Weekly grocery run — check the fridge first.");
        task1.setDueDate(LocalDate.now().plusDays(2));
        task1.setPriority(Priority.HIGH);
        task1.setStatus(Status.TO_DO);
        task1.setCategory("Personal");
        task1.setReminderNote("Check fridge before leaving");
        task1.setUser(demo);
        taskRepository.save(task1);

        PersonalTask task2 = new PersonalTask();
        task2.setTitle("Doctor appointment");
        task2.setDescription("Annual physical — bring insurance card.");
        task2.setDueDate(LocalDate.now().plusDays(5));
        task2.setPriority(Priority.HIGH);
        task2.setStatus(Status.IN_PROGRESS);
        task2.setCategory("Personal");
        task2.setReminderNote("Bring insurance card and photo ID");
        task2.setUser(demo);
        taskRepository.save(task2);

        PersonalTask task3 = new PersonalTask();
        task3.setTitle("Call dentist");
        task3.setDescription("Schedule annual checkup.");
        task3.setDueDate(LocalDate.now().minusDays(1));
        task3.setPriority(Priority.MEDIUM);
        task3.setStatus(Status.COMPLETED);
        task3.setCategory("Personal");
        task3.setReminderNote("Ask about teeth whitening options");
        task3.setUser(demo);
        taskRepository.save(task3);

        // --- WorkTask seeds ---

        WorkTask task4 = new WorkTask();
        task4.setTitle("Q2 Status Report");
        task4.setDescription("Compile Q2 metrics and submit to manager.");
        task4.setDueDate(LocalDate.now().plusDays(7));
        task4.setPriority(Priority.HIGH);
        task4.setStatus(Status.IN_PROGRESS);
        task4.setCategory("Work");
        task4.setProjectName("Q2 Analytics");
        task4.setUser(demo);
        taskRepository.save(task4);

        WorkTask task5 = new WorkTask();
        task5.setTitle("Team standup prep");
        task5.setDescription("Prepare notes for Monday standup meeting.");
        task5.setDueDate(LocalDate.now().plusDays(3));
        task5.setPriority(Priority.LOW);
        task5.setStatus(Status.TO_DO);
        task5.setCategory("Work");
        task5.setProjectName("Agile Sprint 4");
        task5.setUser(demo);
        taskRepository.save(task5);

        WorkTask task6 = new WorkTask();
        task6.setTitle("Code review");
        task6.setDescription("Review pull requests from backend team.");
        task6.setDueDate(LocalDate.now().minusDays(2));
        task6.setPriority(Priority.MEDIUM);
        task6.setStatus(Status.COMPLETED);
        task6.setCategory("Work");
        task6.setProjectName("Backend Refactor");
        task6.setUser(demo);
        taskRepository.save(task6);

        System.out.println("=== ToDoey: Demo data seeded. Login with username=demo, password=Demo1234! ===");
    }
}
