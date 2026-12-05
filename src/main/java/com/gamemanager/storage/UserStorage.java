package com.gamemanager.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.gamemanager.model.User;
import com.gamemanager.util.Cipher;

// Reads and writes user_accounts.txt
public class UserStorage {

    private final Path file;

    // UserStorage Constructors
    public UserStorage() {
        this(Paths.get("data/user_accounts.txt"));
    }

    public UserStorage(Path file) {
        this.file = file;
    }

    // Loads users from file into a users List
    public List<User> loadUsers() {
        List<User> users = new ArrayList<>();

        if(!Files.exists(file)) {
            return users;
        }

        try {
            List<String> lines = Files.readAllLines(file);
            for ( String line : lines) {
                int split = line.indexOf(":");
                if (split > 0) {
                    String username = line.substring(0, split);
                    String password = Cipher.decrypt(line.substring(split + 1));
                    users.add(new User(username, password));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read file " + file, e);
        }

        return users;
    }

    // Saves the user to the user file
    public void saveUsers(List<User> users) {
        List<String> lines = new ArrayList<>();
        for (User user : users) {
            lines.add(user.getUsername() + ":" + Cipher.encrypt(user.getPassword()));
        }

        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(file, lines);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write to " + file, e);
        }
    }
    // Creates a new user
    public User createUser(String username, String password) throws InvalidAccountException {
        if (username == null || password == null) {
            throw new InvalidAccountException("Username and password are required.");
        }
        username = username.trim();
        if (username.isEmpty() || password.isEmpty()) {
            throw new InvalidAccountException("Username and password cannot be blank.");
        }
        if (username.contains(":")) {
            throw new InvalidAccountException("Username cannot contain a colon.");
        }

        List<User> users = loadUsers();
        for (User existing : users) {
            if (existing.getUsername().equalsIgnoreCase(username)) {
                throw new InvalidAccountException("Username is taken.");
            }
        }

        User newUser = new User(username, password);
        users.add(newUser);
        saveUsers(users);
        return newUser;
    }

    // Authenticates the user entered username and password is valid
    public User authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        username = username.trim();
        for (User user : loadUsers()) {
            if (user.getUsername().equalsIgnoreCase(username) 
                    && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

}
