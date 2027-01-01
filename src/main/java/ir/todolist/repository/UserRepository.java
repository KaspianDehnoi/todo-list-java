
package ir.todolist.repository;

import ir.todolist.domain.User;
import java.util.Optional;
import java.util.UUID;

/**
 * Defines data access operations for User entities.
 */
public interface UserRepository {

    /**
     * Saves a user.
     * If a user with the same ID exists, it is replaced.
     *
     * @param user the user to save
     */
    void save(User user);

    /**
     * Finds a user by ID.
     *
     * @param id the user's unique ID
     * @return an Optional containing the user if found,
     *         or an empty Optional otherwise
     */
    Optional<User> findById(UUID id);

    /**
     * Finds a user by username.
     *
     * @param username the username to search for
     * @return an Optional containing the user if found,
     *         or an empty Optional otherwise
     */
    Optional<User> findByUsername(String username);
}
