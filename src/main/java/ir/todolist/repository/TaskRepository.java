package ir.todolist.repository;

import ir.todolist.domain.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository {

    void save(Task task);

    Optional<Task> findById(UUID id);

    List<Task> findByListId(UUID listId);

    void deleteById(UUID id);

    List<Task> findOverdueTasksBefore(LocalDate date);
}