
package ir.todolist.service;

import ir.todolist.domain.User;
import ir.todolist.repository.UserRepository;

import java.util.Optional;
import java.util.UUID;

public class UserService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    private User currentUser;

    public UserService(
            UserRepository userRepository,
            PasswordHasher passwordHasher
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    public User register(String username, String password) {

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }

        username = username.trim();

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }

        User user = new User(
                UUID.randomUUID(),
                username,
                passwordHasher.hash(password)
        );

        userRepository.save(user);

        return user;
    }

    public User login(String username, String password) {

        if (username == null || username.trim().isEmpty()
                || password == null) {
            throw new IllegalArgumentException(
                    "Invalid username or password."
            );
        }

        Optional<User> userOptional =
                userRepository.findByUsername(username.trim());

        if (userOptional.isEmpty()
                || !passwordHasher.verify(
                        password,
                        userOptional.get().getPasswordHash()
                )) {
            throw new IllegalArgumentException(
                    "Invalid username or password."
            );
        }

        currentUser = userOptional.get();

        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
