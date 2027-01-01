
package ir.todolist.repository;

import ir.todolist.domain.TodoList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * In-memory implementation of TodoListRepository.
 */
public class InMemoryTodoListRepository implements TodoListRepository {

    private final Map<UUID, TodoList> todoLists = new HashMap<>();

    @Override
    public void save(TodoList todoList) {
        if (todoList == null) {
            throw new IllegalArgumentException("TodoList cannot be null.");
        }

        todoLists.put(todoList.getId(), todoList);
    }

    @Override
    public Optional<TodoList> findById(UUID id) {
        return Optional.ofNullable(todoLists.get(id));
    }

    @Override
    public List<TodoList> findByOwnerId(UUID ownerId) {
        List<TodoList> result = new ArrayList<>();

        if (ownerId == null) {
            return result;
        }

        for (TodoList todoList : todoLists.values()) {
            if (todoList.getOwnerId().equals(ownerId)) {
                result.add(todoList);
            }
        }

        return result;
    }

    @Override
    public Optional<TodoList> findByOwnerIdAndName(
            UUID ownerId,
            String name
    ) {
        if (ownerId == null || name == null) {
            return Optional.empty();
        }

        return todoLists.values().stream()
                .filter(todoList -> todoList.getOwnerId().equals(ownerId))
                .filter(todoList -> todoList.getName().equals(name))
                .findFirst();
    }

    @Override
    public void deleteById(UUID id) {
        todoLists.remove(id);
    }
}
