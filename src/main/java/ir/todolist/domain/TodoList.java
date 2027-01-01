
package ir.todolist.domain;

import java.util.UUID;

public class TodoList {

    private final UUID id;
    private final UUID ownerId;
    private final String name;

    public TodoList(UUID id, UUID ownerId, String name) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getName() {
        return name;
    }
}
