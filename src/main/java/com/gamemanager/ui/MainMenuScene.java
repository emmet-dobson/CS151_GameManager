package com.gamemanager.ui;

import com.gamemanager.App;
import com.gamemanager.games.blackjack.BlackjackGame;
import com.gamemanager.games.blackjack.BlackjackScene;
import com.gamemanager.games.connectfour.ConnectFourGame;
import com.gamemanager.games.connectfour.ConnectFourScene;
import com.gamemanager.games.snake.SnakeGame;
import com.gamemanager.games.snake.SnakeScene;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Left: top 5 high scores. Right: 2x2 grid of game buttons (3 games + 1 empty slot).
 * TODO: fill top-5 list from HighScoreStorage; wire game buttons to scenes.
 */
public class MainMenuScene {

    private final App app;
    private final BorderPane view = new BorderPane();

    public MainMenuScene(App app) {
        this.app = app;

        HBox content = new HBox(20, buildScoresPanel(), buildGamesPanel());
        content.setAlignment(Pos.CENTER);
        view.setCenter(content);
    }

    // --------------- High Scores Side ---------------
    private VBox buildScoresPanel() {
        VBox scoresPanel = new VBox(6, new Label("Top 5 High Scores"));
        
        return scoresPanel;
    }


    // --------------- Games Side ---------------

    private GridPane buildGamesPanel() {
        GridPane gamesPanel = new GridPane();
        gamesPanel.setHgap(12);
        gamesPanel.setVgap(12);

        Button blackjack = new Button("Blackjack");
        blackjack.setOnAction(e -> {
            User user = app.getCurrentUser();
            BlackjackGame game = new BlackjackGame();
            game.setHumanName(user.getUsername());
            app.setCenter(new BlackjackScene(app, game).getView());
        });
        
        games.add(blackjack, 0, 0); 
        games.add(new Button("Snake"), 1, 0);
        games.add(new Button("Connect Four"), 0, 1);
        games.add(new Button("(Empty)"), 1, 1);

        view.setLeft(scores);
        view.setCenter(games);
        Button snake = new Button("Snake");
        Button connectFour = new Button("Connect Four");
        Button empty = new Button("Coming soon...");
        gamesPanel.add(blackjack, 0, 0);
        gamesPanel.add(snake, 1, 0);
        gamesPanel.add(connectFour, 0, 1);
        gamesPanel.add(empty, 1, 1);

        blackjack.setOnAction(e -> app.setCenter(new BlackjackScene(app, new BlackjackGame()).getView()));
        snake.setOnAction(e -> app.setCenter(new SnakeScene(app, new SnakeGame()).getView()));
        connectFour.setOnAction(e -> app.setCenter(new ConnectFourScene(app, new ConnectFourGame()).getView()));
        
        return gamesPanel;
    }

    public Node getView() {
        return view;
    }
}
