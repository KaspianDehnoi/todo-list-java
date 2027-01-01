package ir.todolist.domain;

import java.time.LocalDate;
import java.util.UUID;

public class Task {

    private final UUID id;
    private final UUID listId;
    private String title;
    private Priority priority;
    private LocalDate deadline;
    private boolean completed;

    public Task(UUID id, UUID listId, String title, Priority priority, LocalDate deadline) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
        this.completed = false;
    }

    public UUID getId() {
        return id;
    }

    public UUID getListId() {
        return listId;
    }

    public String getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void update(String title, Priority priority, LocalDate deadline) {
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
    }

    public void markCompleted() {
        this.completed = true;
    }

    public void markIncomplete() {
        this.completed = false;
    }
}