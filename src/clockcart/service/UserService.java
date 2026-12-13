package clockcart.service;

import clockcart.model.Donor;
import clockcart.model.Receiver;
import clockcart.model.User;
import clockcart.storage.FileManager;
import java.util.ArrayList;

public class UserService {
    private ArrayList<User> users;
    private FileManager fileManager;

    public UserService(FileManager fileManager) {
        this.fileManager = fileManager;
        this.users = fileManager.loadUsers();
    }

    // Register a new Donor or Receiver
    public void register(String username, String password, String role) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (username.contains("|") || password.contains("|")) {
            throw new IllegalArgumentException("Username and password cannot contain '|'.");
        }

        String cleanUsername = username.trim();
        String cleanPassword = password.trim();

        // Prevent duplicate usernames (case-insensitive)
        for (User existingUser : users) {
            if (existingUser.getUsername().equalsIgnoreCase(cleanUsername)) {
                throw new IllegalArgumentException("Username '" + cleanUsername + "' already exists.");
            }
        }

        // Create the right child class based on role
        User newUser;
        if ("Donor".equalsIgnoreCase(role)) {
            newUser = new Donor(cleanUsername, cleanPassword);
        } else if ("Receiver".equalsIgnoreCase(role)) {
            newUser = new Receiver(cleanUsername, cleanPassword);
        } else {
            throw new IllegalArgumentException("Invalid role. Choose Donor or Receiver.");
        }

        users.add(newUser);
        fileManager.saveUsers(users);
    }

    // Log in an existing user; returns the User object if valid, or throws an error
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter your username.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter your password.");
        }

        String cleanUsername = username.trim();
        String cleanPassword = password.trim();

        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(cleanUsername)
                    && user.getPassword().equals(cleanPassword)) {
                return user;
            }
        }

        throw new IllegalArgumentException("Invalid username or password.");
    }

    public ArrayList<User> getAllUsers() {
        return users;
    }
}