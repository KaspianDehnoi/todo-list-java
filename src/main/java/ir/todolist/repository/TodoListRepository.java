package ir.todolist.repository;

import ir.todolist.domain.TodoList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TodoListRepository {

    void save(TodoList todoList);

    Optional<TodoList> findById(UUID id);

    List<TodoList> findByOwnerId(UUID ownerId);

    Optional<TodoList> findByOwnerIdAndName(UUID ownerId, String name);

    void deleteById(UUID id);
}