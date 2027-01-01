
package ir.todolist.service;

import ir.todolist.domain.Priority;
import ir.todolist.domain.Task;
import ir.todolist.domain.TodoList;
import ir.todolist.domain.User;
import ir.todolist.repository.TaskRepository;
import ir.todolist.repository.TodoListRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class TaskService {

    private final TaskRepository taskRepository;
    private final TodoListRepository todoListRepository;

    public TaskService(
            TaskRepository taskRepository,
            TodoListRepository todoListRepository
    ) {
        this.taskRepository = taskRepository;
        this.todoListRepository = todoListRepository;
    }

    private TodoList getOwnedList(User user, UUID listId) {

        if (user == null) {
            throw new IllegalStateException("Login required.");
        }

        if (listId == null) {
            throw new IllegalArgumentException("Resource not found.");
        }

        return todoListRepository.findById(listId)
                .filter(list -> list.getOwnerId().equals(user.getId()))
                .orElseThrow(() ->
                        new IllegalArgumentException("Resource not found.")
                );
    }

    private Task getOwnedTask(User user, UUID taskId) {

        if (user == null) {
            throw new IllegalStateException("Login required.");
        }

        if (taskId == null) {
            throw new IllegalArgumentException("Resource not found.");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Resource not found.")
                );

        getOwnedList(user, task.getListId());

        return task;
    }

    private void validateTaskData(
            String title,
            Priority priority,
            LocalDate deadline
    ) {

        if (title == null) {
            throw new IllegalArgumentException("Title is required.");
        }

        title = title.trim();

        if (title.isEmpty() || title.length() > 80) {
            throw new IllegalArgumentException(
                    "Title must contain 1 to 80 characters."
            );
        }

        if (priority == null) {
            throw new IllegalArgumentException("Priority is required.");
        }

        if (deadline != null && deadline.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Deadline cannot be in the past."
            );
        }
    }

    public Task addTask(
            User user,
            UUID listId,
            String title,
            Priority priority,
            LocalDate deadline
    ) {

        getOwnedList(user, listId);
        validateTaskData(title, priority, deadline);

        Task task = new Task(
                UUID.randomUUID(),
                listId,
                title.trim(),
                priority,
                deadline
        );

        taskRepository.save(task);

        return task;
    }

    public List<Task> getTasks(User user, UUID listId) {

        getOwnedList(user, listId);

        return taskRepository.findByListId(listId);
    }

    public void editTask(
            User user,
            UUID taskId,
            String title,
            Priority priority,
            LocalDate deadline
    ) {

        Task task = getOwnedTask(user, taskId);

        if (task.isCompleted()) {
            throw new IllegalStateException(
                    "Completed tasks cannot be edited."
            );
        }

        validateTaskData(title, priority, deadline);

        task.update(title.trim(), priority, deadline);

        taskRepository.save(task);
    }

    public void toggleTaskStatus(
            User user,
            UUID taskId,
            boolean completed
    ) {

        Task task = getOwnedTask(user, taskId);

        if (task.isCompleted() == completed) {
            throw new IllegalStateException(
                    "Task is already in the requested status."
            );
        }

        if (completed) {
            task.markCompleted();
        } else {
            task.markIncomplete();
        }

        taskRepository.save(task);
    }

    public void deleteTask(User user, UUID taskId) {

        getOwnedTask(user, taskId);

        taskRepository.deleteById(taskId);
    }

    public List<Task> getOverdueTasks(User user) {

        if (user == null) {
            throw new IllegalStateException("Login required.");
        }

        List<Task> result = new ArrayList<>();

        List<Task> overdueTasks =
                taskRepository.findOverdueTasksBefore(LocalDate.now());

        for (Task task : overdueTasks) {

            todoListRepository.findById(task.getListId())
                    .filter(list ->
                            list.getOwnerId().equals(user.getId())
                    )
                    .ifPresent(list -> result.add(task));
        }

        result.sort(
                Comparator.comparing(Task::getDeadline)
                        .thenComparing(Task::getId)
        );

        return result;
    }
}
