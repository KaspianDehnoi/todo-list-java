
package ir.todolist.repository;

import ir.todolist.domain.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Defines data access operations for Task entities.
 */
public interface TaskRepository {

    /**
     * Saves a task.
     * If a task with the same ID exists, it is replaced.
     *
     * @param task the task to save
     */
    void save(Task task);

    /**
     * Finds a task by its unique ID.
     *
     * @param id the task ID
     * @return an Optional containing the task if found,
     *         or an empty Optional otherwise
     */
    Optional<Task> findById(UUID id);

    /**
     * Finds all tasks belonging to a specific todo list.
     *
     * @param listId the todo list ID
     * @return a list of tasks, or an empty list if none exist
     */
    List<Task> findByListId(UUID listId);

    /**
     * Deletes a task by its unique ID.
     * Does nothing if no task with the given ID exists.
     *
     * @param id the task ID
     */
    void deleteById(UUID id);

    /**
     * Finds incomplete tasks with a deadline strictly before the given date.
     * Results are ordered by deadline from oldest to newest,
     * then by task ID in ascending order.
     *
     * @param date the reference date
     * @return overdue tasks, or an empty list if none exist
     */
    List<Task> findOverdueTasksBefore(LocalDate date);
}
