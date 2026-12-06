package com.gamemanager.ui;

import com.gamemanager.App;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/** Persistent toolbar. Always contains "Main Menu"; games may add buttons later. */
public class Toolbar extends HBox {

    private final Label userLabel = new Label();

    public Toolbar(App app) {
        setSpacing(10);
        setPadding(new Insets(8));
        setAlignment(Pos.CENTER_LEFT);
        setStyle("-fx-border-color: gray; -fx-border-width: 0 0 2 0;");

        Button mainMenu = new Button("Main Menu");
        mainMenu.setOnAction(e -> app.showMainMenu());

        Button logout = new Button("Logout");
        logout.setOnAction(e -> app.showLogin());

        userLabel.setStyle(null);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        getChildren().addAll(mainMenu, spacer, logout, userLabel);
    }

    public void setUsername(String username) {
        userLabel.setText("Logged in as " + username);
    }
}
