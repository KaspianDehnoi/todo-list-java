
package ir.todolist.cli;

import ir.todolist.domain.Priority;
import ir.todolist.domain.TodoList;
import ir.todolist.domain.Task;
import ir.todolist.service.UserService;
import ir.todolist.service.TodoListService;
import ir.todolist.service.TaskService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class TodoListCLI {

    private final Scanner scanner;
    private final UserService userService;
    private final TodoListService todoListService;
    private final TaskService taskService;

    public TodoListCLI(
            UserService userService,
            TodoListService todoListService,
            TaskService taskService
    ) {
        this.scanner = new Scanner(System.in);
        this.userService = userService;
        this.todoListService = todoListService;
        this.taskService = taskService;
    }

    public void start() {

        System.out.println("Welcome to To-Do List Application!");

        boolean running = true;

        while (running) {

            if (!userService.isLoggedIn()) {
                running = showGuestMenu();
            } else {
                running = showUserMenu();
            }
        }

        System.out.println("Goodbye!");
    }

    private boolean showGuestMenu() {

        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine();

        switch (choice) {

            case "1":
                register();
                break;

            case "2":
                login();
                break;

            case "3":
                return false;

            default:
                System.out.println("Invalid option.");
        }

        return true;
    }

    private void register() {

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        try {
            userService.register(username, password);
            System.out.println("Registration successful!");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void login() {

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        try {
            userService.login(username, password);
            System.out.println("Login successful!");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private boolean showUserMenu() {

        System.out.println("\n--- User Menu ---");
        System.out.println("1. Create a list");
        System.out.println("2. View my lists");
        System.out.println("3. Delete a list");
        System.out.println("4. Manage tasks");
        System.out.println("5. View overdue tasks");
        System.out.println("6. Logout");
        System.out.println("7. Exit");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine();

        switch (choice) {

            case "1":
                createList();
                break;

            case "2":
                viewLists();
                break;

            case "3":
                deleteList();
                break;

            case "4":
                manageTasks();
                break;

            case "5":
                viewOverdueTasks();
                break;

            case "6":
                userService.logout();
                System.out.println("Logged out successfully.");
                break;

            case "7":
                return false;

            default:
                System.out.println("Invalid option.");
        }

        return true;
    }

    private void createList() {

        System.out.print("Enter list name: ");
        String name = scanner.nextLine();

        try {
            TodoList todoList = todoListService.createList(
                    userService.getCurrentUser(),
                    name
            );

            System.out.println(
                    "List created successfully. ID: " + todoList.getId()
            );

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewLists() {

        List<TodoList> lists = todoListService.getMyLists(
                userService.getCurrentUser()
        );

        if (lists.isEmpty()) {
            System.out.println("You have no lists.");
            return;
        }

        System.out.println("\n--- My Lists ---");

        for (TodoList list : lists) {

            long incompleteCount = taskService
                    .getTasks(userService.getCurrentUser(), list.getId())
                    .stream()
                    .filter(task -> !task.isCompleted())
                    .count();

            System.out.println("ID: " + list.getId());
            System.out.println("Name: " + list.getName());
            System.out.println("Incomplete tasks: " + incompleteCount);
            System.out.println("--------------------");
        }
    }

    private void deleteList() {

        List<TodoList> lists = todoListService.getMyLists(
                userService.getCurrentUser()
        );

        if (lists.isEmpty()) {
            System.out.println("You have no lists to delete.");
            return;
        }

        System.out.println("\n--- My Lists ---");

        for (TodoList list : lists) {
            System.out.println(
                    list.getId() + " | " + list.getName()
            );
        }

        System.out.print("Enter list ID to delete: ");

        try {
            UUID listId = UUID.fromString(scanner.nextLine());

            boolean listExists = lists.stream()
                    .anyMatch(list -> list.getId().equals(listId));

            if (!listExists) {
                System.out.println("Resource not found.");
                return;
            }

            System.out.print(
                    "Are you sure you want to delete this list? (y/n): "
            );

            String confirmation = scanner.nextLine();

            if (!confirmation.equalsIgnoreCase("y")) {
                System.out.println("Deletion cancelled.");
                return;
            }

            todoListService.deleteList(
                    userService.getCurrentUser(),
                    listId
            );

            System.out.println("List deleted successfully!");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void manageTasks() {

        List<TodoList> lists = todoListService.getMyLists(
                userService.getCurrentUser()
        );

        if (lists.isEmpty()) {
            System.out.println("You have no lists. Create a list first.");
            return;
        }

        System.out.println("\n--- Select a List ---");

        for (TodoList list : lists) {
            System.out.println(
                    list.getId() + " | " + list.getName()
            );
        }

        System.out.print("Enter list ID: ");

        try {
            UUID listId = UUID.fromString(scanner.nextLine());

            boolean belongsToUser = lists.stream()
                    .anyMatch(list -> list.getId().equals(listId));

            if (!belongsToUser) {
                System.out.println("Resource not found.");
                return;
            }

            showTaskMenu(listId);

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid list ID.");
        }
    }

    private void showTaskMenu(UUID listId) {

        boolean managing = true;

        while (managing) {

            System.out.println("\n--- Task Menu ---");
            System.out.println("1. View tasks");
            System.out.println("2. Add task");
            System.out.println("3. Edit task");
            System.out.println("4. Change task status");
            System.out.println("5. Delete task");
            System.out.println("6. Back");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1":
                    viewTasks(listId);
                    break;

                case "2":
                    addTask(listId);
                    break;

                case "3":
                    editTask(listId);
                    break;

                case "4":
                    changeTaskStatus(listId);
                    break;

                case "5":
                    deleteTask(listId);
                    break;

                case "6":
                    managing = false;
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void viewTasks(UUID listId) {

        List<Task> tasks = taskService.getTasks(
                userService.getCurrentUser(),
                listId
        );

        if (tasks.isEmpty()) {
            System.out.println("This list has no tasks.");
            return;
        }

        System.out.println("\n--- Tasks ---");

        for (Task task : tasks) {

            System.out.println("ID: " + task.getId());
            System.out.println("Title: " + task.getTitle());
            System.out.println("Priority: " + task.getPriority());

            System.out.println(
                    "Deadline: " +
                    (task.getDeadline() == null
                            ? "No deadline"
                            : task.getDeadline())
            );

            System.out.println(
                    "Status: " +
                    (task.isCompleted() ? "Completed" : "Incomplete")
            );

            System.out.println("--------------------");
        }
    }

    private void addTask(UUID listId) {

        System.out.print("Enter task title: ");
        String title = scanner.nextLine();

        System.out.println("Select priority:");
        System.out.println("1. LOW");
        System.out.println("2. MEDIUM");
        System.out.println("3. HIGH");
        System.out.print("Choose an option: ");

        Priority priority;

        switch (scanner.nextLine()) {

            case "1":
                priority = Priority.LOW;
                break;

            case "2":
                priority = Priority.MEDIUM;
                break;

            case "3":
                priority = Priority.HIGH;
                break;

            default:
                System.out.println("Invalid priority.");
                return;
        }

        System.out.print(
                "Enter deadline (YYYY-MM-DD), or press Enter for none: "
        );

        String deadlineInput = scanner.nextLine();

        LocalDate deadline = null;

        if (!deadlineInput.trim().isEmpty()) {
            try {
                deadline = LocalDate.parse(deadlineInput.trim());

            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
                return;
            }
        }

        try {
            Task task = taskService.addTask(
                    userService.getCurrentUser(),
                    listId,
                    title,
                    priority,
                    deadline
            );

            System.out.println(
                    "Task added successfully. ID: " + task.getId()
            );

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void editTask(UUID listId) {

        List<Task> tasks = taskService.getTasks(
                userService.getCurrentUser(),
                listId
        );

        if (tasks.isEmpty()) {
            System.out.println("This list has no tasks.");
            return;
        }

        System.out.println("\n--- Tasks ---");

        for (Task task : tasks) {
            System.out.println(
                    task.getId() + " | " + task.getTitle()
            );
        }

        System.out.print("Enter task ID: ");

        try {
            UUID taskId = UUID.fromString(scanner.nextLine());

            boolean taskExists = tasks.stream()
                    .anyMatch(task -> task.getId().equals(taskId));

            if (!taskExists) {
                System.out.println("Resource not found.");
                return;
            }

            System.out.print("Enter new title: ");
            String title = scanner.nextLine();

            System.out.println("Select new priority:");
            System.out.println("1. LOW");
            System.out.println("2. MEDIUM");
            System.out.println("3. HIGH");
            System.out.print("Choose an option: ");

            Priority priority;

            switch (scanner.nextLine()) {

                case "1":
                    priority = Priority.LOW;
                    break;

                case "2":
                    priority = Priority.MEDIUM;
                    break;

                case "3":
                    priority = Priority.HIGH;
                    break;

                default:
                    System.out.println("Invalid priority.");
                    return;
            }

            System.out.print(
                    "Enter new deadline (YYYY-MM-DD), or press Enter to remove deadline: "
            );

            String deadlineInput = scanner.nextLine();

            LocalDate deadline = null;

            if (!deadlineInput.trim().isEmpty()) {
                deadline = LocalDate.parse(deadlineInput.trim());
            }

            taskService.editTask(
                    userService.getCurrentUser(),
                    taskId,
                    title,
                    priority,
                    deadline
            );

            System.out.println("Task updated successfully!");

        } catch (DateTimeParseException e) {
            System.out.println("Invalid date. Use YYYY-MM-DD.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void changeTaskStatus(UUID listId) {

        List<Task> tasks = taskService.getTasks(
                userService.getCurrentUser(),
                listId
        );

        if (tasks.isEmpty()) {
            System.out.println("This list has no tasks.");
            return;
        }

        System.out.println("\n--- Tasks ---");

        for (Task task : tasks) {
            System.out.println(
                    task.getId() + " | " +
                    task.getTitle() + " | " +
                    (task.isCompleted() ? "Completed" : "Incomplete")
            );
        }

        System.out.print("Enter task ID: ");

        try {
            UUID taskId = UUID.fromString(scanner.nextLine());

            Task selectedTask = tasks.stream()
                    .filter(task -> task.getId().equals(taskId))
                    .findFirst()
                    .orElse(null);

            if (selectedTask == null) {
                System.out.println("Resource not found.");
                return;
            }

            System.out.println("1. Mark as completed");
            System.out.println("2. Mark as incomplete");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            boolean completed;

            if (choice.equals("1")) {
                completed = true;
            } else if (choice.equals("2")) {
                completed = false;
            } else {
                System.out.println("Invalid option.");
                return;
            }

            taskService.toggleTaskStatus(
                    userService.getCurrentUser(),
                    taskId,
                    completed
            );

            System.out.println("Task status updated successfully!");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void deleteTask(UUID listId) {

        List<Task> tasks = taskService.getTasks(
                userService.getCurrentUser(),
                listId
        );

        if (tasks.isEmpty()) {
            System.out.println("This list has no tasks.");
            return;
        }

        System.out.println("\n--- Tasks ---");

        for (Task task : tasks) {
            System.out.println(
                    task.getId() + " | " + task.getTitle()
            );
        }

        System.out.print("Enter task ID: ");

        try {
            UUID taskId = UUID.fromString(scanner.nextLine());

            boolean taskExists = tasks.stream()
                    .anyMatch(task -> task.getId().equals(taskId));

            if (!taskExists) {
                System.out.println("Resource not found.");
                return;
            }

            System.out.print(
                    "Are you sure you want to delete this task? (y/n): "
            );

            String confirmation = scanner.nextLine();

            if (!confirmation.equalsIgnoreCase("y")) {
                System.out.println("Deletion cancelled.");
                return;
            }

            taskService.deleteTask(
                    userService.getCurrentUser(),
                    taskId
            );

            System.out.println("Task deleted successfully!");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewOverdueTasks() {

        List<Task> tasks = taskService.getOverdueTasks(
                userService.getCurrentUser()
        );

        if (tasks.isEmpty()) {
            System.out.println("You have no overdue tasks.");
            return;
        }

        System.out.println("\n--- Overdue Tasks ---");

        List<TodoList> lists = todoListService.getMyLists(
                userService.getCurrentUser()
        );

        for (Task task : tasks) {

            String listName = lists.stream()
                    .filter(list -> list.getId().equals(task.getListId()))
                    .map(TodoList::getName)
                    .findFirst()
                    .orElse("Unknown");

            System.out.println("Task: " + task.getTitle());
            System.out.println("List: " + listName);
            System.out.println("Deadline: " + task.getDeadline());
            System.out.println("--------------------");
        }
    }
}
