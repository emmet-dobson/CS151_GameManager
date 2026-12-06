package com.gamemanager.ui;

import com.gamemanager.App;
import com.gamemanager.model.User;
import com.gamemanager.storage.InvalidAccountException;
import com.gamemanager.storage.UserStorage;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

// Login screen
public class LoginScene {

    private final App app;
    private final UserStorage userStorage = new UserStorage();
    private final VBox view = new VBox(12);
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label messageLabel = new Label();

    // LoginScene Constructor
    public LoginScene(App app) {
        this.app = app;
        
        Label title = new Label("Game Manager");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(300);
        usernameField.setStyle("-fx-font-size: 15px;");
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(300);
        passwordField.setStyle("-fx-font-size: 15px;");
        messageLabel.setStyle("-fx-font-size: 15px; -fx-text-fill: red;");

        
        Button loginButton = new Button("Log In");
        loginButton.setStyle("-fx-font-size: 15px;");
        Button createAccountButton = new Button("Create Account");
        createAccountButton.setStyle("-fx-font-size: 15px;");
        loginButton.setOnAction(e -> login());
        createAccountButton.setOnAction(e -> createAccount());

        HBox buttons = new HBox(12, loginButton, createAccountButton);
        buttons.setAlignment(Pos.CENTER);

        view.setAlignment(Pos.CENTER);
        view.getChildren().addAll(title, usernameField, passwordField, buttons, messageLabel);

        usernameField.setOnAction(e -> login());
        passwordField.setOnAction(e -> login());
    }

    // Handles logging a user in
    private void login() {
        User user = userStorage.authenticate(usernameField.getText(), passwordField.getText());
        if (user == null) {
            errorMessage("Wrong username or password.");
        } else {
            app.onLoginSuccess(user);
        }
    }

    // Handles creating a new account
    private void createAccount() {
        try {
            User user = userStorage.createUser(usernameField.getText(), passwordField.getText());
            app.onLoginSuccess(user);
        } catch (InvalidAccountException e) {
            errorMessage(e.getMessage());
        }
    }

    // Shows error message to user
    private void errorMessage(String message) {
        messageLabel.setText(message);
    }

    public Node getView() {
        return view;
    }
}
