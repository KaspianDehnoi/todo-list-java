
package ir.todolist.repository;

import ir.todolist.domain.TodoList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Defines data access operations for TodoList entities.
 */
public interface TodoListRepository {

    /**
     * Saves a todo list.
     * If a list with the same ID exists, it is replaced.
     *
     * @param todoList the todo list to save
     */
    void save(TodoList todoList);

    /**
     * Finds a todo list by its unique ID.
     *
     * @param id the list ID
     * @return an Optional containing the list if found,
     *         or an empty Optional otherwise
     */
    Optional<TodoList> findById(UUID id);

    /**
     * Finds all todo lists belonging to a specific user.
     *
     * @param ownerId the owner's user ID
     * @return a list of the user's todo lists,
     *         or an empty list if none exist
     */
    List<TodoList> findByOwnerId(UUID ownerId);

    /**
     * Finds a todo list by its owner's ID and name.
     *
     * @param ownerId the owner's user ID
     * @param name the list name
     * @return an Optional containing the matching list if found,
     *         or an empty Optional otherwise
     */
    Optional<TodoList> findByOwnerIdAndName(UUID ownerId, String name);

    /**
     * Deletes a todo list by its unique ID.
     * Does nothing if no list with the given ID exists.
     *
     * @param id the list ID
     */
    void deleteById(UUID id);
}
