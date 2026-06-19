package com.todoey.repository;

import com.todoey.model.BaseTask;
import com.todoey.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * TaskRepository — data access layer for BaseTask entities.
 *
 * Because BaseTask is the root of the JPA inheritance hierarchy,
 * querying through BaseTask returns both PersonalTask and WorkTask rows.
 * Spring Data JPA resolves each row to the correct subclass automatically
 * using the task_type discriminator column.
 */
@Repository
public interface TaskRepository extends JpaRepository<BaseTask, Long> {

    /**
     * Returns all tasks belonging to a specific user.
     * Used by the dashboard to display the authenticated user's tasks only.
     */
    List<BaseTask> findByUser(User user);

    /**
     * Returns a specific task by ID, only if it belongs to the given user.
     * Prevents users from accessing other users' tasks.
     */
    Optional<BaseTask> findByIdAndUser(Long id, User user);
}
