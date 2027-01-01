# To-Do List Management System

A Java-based command-line application for managing personal to-do lists and tasks. The project is developed as part of a Software Design Principles course, with an emphasis on layered architecture, SOLID principles, and in-memory data management.

## Features

### User Management
- User registration with unique usernames.
- Password validation (minimum 8 characters).
- Password hashing using PBKDF2.
- User login and logout.

### To-Do List Management
- Create personal to-do lists.
- View all lists belonging to the logged-in user.
- Prevent duplicate list names for the same user.
- Delete lists only when they contain no tasks.

### Task Management
- Add tasks to a specific to-do list.
- Set task titles, priorities, and optional deadlines.
- Support three priority levels: `LOW`, `MEDIUM`, and `HIGH`.
- View tasks and their completion status.
- Edit incomplete tasks.
- Mark tasks as completed or incomplete.
- Delete tasks with confirmation.
- View overdue tasks across personal lists.

### Data Access and Security
- Users can access only their own lists and tasks.
- Repository interfaces separate business logic from data storage.
- In-memory repositories store application data during execution.

## Technologies

- Java 17
- Java Collections Framework
- Java Date and Time API
- UUID for unique identifiers
- PBKDF2 password hashing
- Git and GitHub

## Architecture

The application follows a layered architecture:

- **Bootstrap Layer:** Initializes the application and its dependencies.
- **CLI Layer:** Handles user interaction and command-line input/output.
- **Service Layer:** Implements application business logic and validation.
- **Repository Layer:** Defines data access interfaces and in-memory implementations.
- **Domain Layer:** Contains the core entities and priority enumeration.

## Project Structure

```text
src/
└── main/
    └── java/
        └── ir/
            └── todolist/
                ├── bootstrap/
                │   └── Main.java
                ├── cli/
                │   └── TodoListCLI.java
                ├── domain/
                │   ├── Priority.java
                │   ├── Task.java
                │   ├── TodoList.java
                │   └── User.java
                ├── repository/
                │   ├── InMemoryTaskRepository.java
                │   ├── InMemoryTodoListRepository.java
                │   ├── InMemoryUserRepository.java
                │   ├── TaskRepository.java
                │   ├── TodoListRepository.java
                │   └── UserRepository.java
                └── service/
                    ├── PasswordHasher.java
                    ├── TaskService.java
                    ├── TodoListService.java
                    └── UserService.java
```

## Requirements

- Java Development Kit (JDK) 17 or later
- Git (optional, for cloning the repository)

## How to Run

### 1. Clone the repository

```bash
git clone https://github.com/KaspianDehnoi/todo-list-java.git
```

### 2. Navigate to the project directory

```bash
cd todo-list-java
```

### 3. Compile the source files

On Windows PowerShell:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object FullName)
```

### 4. Run the application

```bash
java -cp out ir.todolist.bootstrap.Main
```

## Data Storage

The application currently uses in-memory storage through Java collections. Data is not persisted between application sessions and will be lost when the program terminates.

## Design Principles

The project applies key software design principles:

- **Single Responsibility Principle (SRP):** Separates user interaction, business logic, domain models, and data access.
- **Dependency Inversion Principle (DIP):** Services depend on repository interfaces rather than concrete storage implementations.
- **Constructor Injection:** Dependencies are provided through constructors.
- **Encapsulation:** Domain objects control access to their internal state.

## Repository

GitHub: https://github.com/KaspianDehnoi/todo-list-java

## Academic Context

Developed as a university midterm project for the Software Design Principles course.