package ir.todolist.bootstrap;

import ir.todolist.repository.*;
import ir.todolist.service.*;
import ir.todolist.cli.TodoListCLI;

public class Main {

    public static void main(String[] args) {

        UserRepository userRepository =
                new InMemoryUserRepository();

        TodoListRepository todoListRepository =
                new InMemoryTodoListRepository();

        TaskRepository taskRepository =
                new InMemoryTaskRepository();

        PasswordHasher passwordHasher = new PasswordHasher();

        UserService userService =
                new UserService(userRepository, passwordHasher);

        TodoListService todoListService =
                new TodoListService(todoListRepository, taskRepository);

        TaskService taskService =
                new TaskService(taskRepository, todoListRepository);

        TodoListCLI cli = new TodoListCLI(
                userService,
                todoListService,
                taskService
        );

        cli.start();
    }
}