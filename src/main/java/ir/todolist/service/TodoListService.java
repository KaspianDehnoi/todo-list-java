
package ir.todolist.service;

import ir.todolist.domain.TodoList;
import ir.todolist.domain.User;
import ir.todolist.repository.TaskRepository;
import ir.todolist.repository.TodoListRepository;

import java.util.List;
import java.util.UUID;

public class TodoListService {

    private final TodoListRepository todoListRepository;
    private final TaskRepository taskRepository;

    public TodoListService(
            TodoListRepository todoListRepository,
            TaskRepository taskRepository
    ) {
        this.todoListRepository = todoListRepository;
        this.taskRepository = taskRepository;
    }

    public TodoList createList(User user, String name) {

        if (user == null) {
            throw new IllegalStateException("Login required.");
        }

        if (name == null) {
            throw new IllegalArgumentException("List name is required.");
        }

        name = name.trim();

        if (name.isEmpty() || name.length() > 40) {
            throw new IllegalArgumentException(
                    "List name must contain 1 to 40 characters."
            );
        }

        if (todoListRepository
                .findByOwnerIdAndName(user.getId(), name)
                .isPresent()) {
            throw new IllegalArgumentException(
                    "A list with this name already exists."
            );
        }

        TodoList todoList = new TodoList(
                UUID.randomUUID(),
                user.getId(),
                name
        );

        todoListRepository.save(todoList);

        return todoList;
    }

    public List<TodoList> getMyLists(User user) {

        if (user == null) {
            throw new IllegalStateException("Login required.");
        }

        return todoListRepository.findByOwnerId(user.getId());
    }

    public void deleteList(User user, UUID listId) {

        if (user == null) {
            throw new IllegalStateException("Login required.");
        }

        if (listId == null) {
            throw new IllegalArgumentException("Resource not found.");
        }

        TodoList todoList = todoListRepository.findById(listId)
                .filter(list -> list.getOwnerId().equals(user.getId()))
                .orElseThrow(() ->
                        new IllegalArgumentException("Resource not found.")
                );

        if (!taskRepository.findByListId(listId).isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete a list that contains tasks."
            );
        }

        todoListRepository.deleteById(todoList.getId());
    }
}
