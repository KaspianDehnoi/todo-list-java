
package ir.todolist.repository;

import ir.todolist.domain.Task;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * In-memory implementation of TaskRepository.
 */
public class InMemoryTaskRepository implements TaskRepository {

    private final Map<UUID, Task> tasks = new HashMap<>();

    @Override
    public void save(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null.");
        }

        tasks.put(task.getId(), task);
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findByListId(UUID listId) {
        List<Task> result = new ArrayList<>();

        if (listId == null) {
            return result;
        }

        for (Task task : tasks.values()) {
            if (task.getListId().equals(listId)) {
                result.add(task);
            }
        }

        return result;
    }

    @Override
    public void deleteById(UUID id) {
        tasks.remove(id);
    }

    @Override
    public List<Task> findOverdueTasksBefore(LocalDate date) {

        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }

        return tasks.values().stream()
                .filter(task -> !task.isCompleted())
                .filter(task -> task.getDeadline() != null)
                .filter(task -> task.getDeadline().isBefore(date))
                .sorted(
                        Comparator.comparing(Task::getDeadline)
                                .thenComparing(Task::getId)
                )
                .toList();
    }
}
