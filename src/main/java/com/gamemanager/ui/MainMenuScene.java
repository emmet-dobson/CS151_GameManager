package com.gamemanager.ui;

import java.util.List;

import com.gamemanager.App;
import com.gamemanager.games.blackjack.BlackjackGame;
import com.gamemanager.games.blackjack.BlackjackScene;
import com.gamemanager.games.connectfour.ConnectFourGame;
import com.gamemanager.games.connectfour.ConnectFourScene;
import com.gamemanager.games.snake.SnakeGame;
import com.gamemanager.games.snake.SnakeScene;
import com.gamemanager.model.HighScore;
import com.gamemanager.model.User;
import com.gamemanager.storage.HighScoreStorage;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

// Left: top 5 high scores. 
// Right: 2x2 grid of game buttons (3 games + 1 empty slot).
public class MainMenuScene {

    private final App app;
    private final BorderPane view = new BorderPane();

    public MainMenuScene(App app) {
        this.app = app;

        HBox content = new HBox(20, buildScoresPanel(), buildGamesPanel());
        content.setAlignment(Pos.CENTER);
        content.setFillHeight(false);
        view.setCenter(content);
    }

    // --------------- High Scores Side ---------------
    private VBox buildScoresPanel() {
        Label title = new Label("Top 5 High Scores");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        VBox scoresPanel = new VBox(6, title);
        scoresPanel.setAlignment(Pos.CENTER_LEFT);
        scoresPanel.setPadding(new Insets(20));
        scoresPanel.setStyle("-fx-border-color: gray; -fx-border-width: 2; -fx-background-color: #f4f4f4;");

        buildTopFive("Blackjack", scoresPanel);
        buildTopFive("Snake", scoresPanel);
        buildTopFive("Connect Four", scoresPanel);
        
        return scoresPanel;
    }

    private void buildTopFive(String game, VBox scoresPanel) {
        HighScoreStorage storage = new HighScoreStorage();
        Label heading = new Label(game);
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: blue;");
        heading.setPadding(new Insets(10, 0, 0, 0));
        scoresPanel.getChildren().add(heading);

        List<HighScore> top = storage.getTopScores(game, 5);
        for (int i = 0; i < 5; i++) {
            String row = (i + 1) + ". ---";
            if (i < top.size()) {
                row = (i + 1) + ". " + top.get(i).getUsername() + " - " + top.get(i).getScore();
            }
            Label rowLabel = new Label(row);
            rowLabel.setStyle("-fx-font-size: 15px;");
            scoresPanel.getChildren().add(rowLabel);
        }
    }


    // --------------- Games Side ---------------

    private GridPane buildGamesPanel() {
        GridPane gamesPanel = new GridPane();
        gamesPanel.setHgap(12);
        gamesPanel.setVgap(12);
        gamesPanel.setAlignment(Pos.CENTER);

        Button blackjack = new Button("Blackjack");
        blackjack.setOnAction(e -> {
            User user = app.getCurrentUser();
            BlackjackGame game = new BlackjackGame();
            game.setHumanName(user.getUsername());
            app.setCenter(new BlackjackScene(app, game).getView());
        });
        
        Button snake = new Button("Snake");
        Button connectFour = new Button("Connect Four");
        Button empty = new Button("Coming soon...");

        blackjack.setPrefSize(200,170);
        blackjack.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        snake.setPrefSize(200,170);
        snake.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        connectFour.setPrefSize(200,170);
        connectFour.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        empty.setPrefSize(200,170);
        empty.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        empty.setDisable(true);

        gamesPanel.add(blackjack, 0, 0);
        gamesPanel.add(snake, 1, 0);
        gamesPanel.add(connectFour, 0, 1);
        gamesPanel.add(empty, 1, 1);

        snake.setOnAction(e -> app.setCenter(new SnakeScene(app, new SnakeGame()).getView()));
        connectFour.setOnAction(e -> app.setCenter(new ConnectFourScene(app, new ConnectFourGame()).getView()));
        
        return gamesPanel;
    }

    public Node getView() {
        return view;
    }
}
