package com.gamemanager.games.snake;

import com.gamemanager.App;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.scene.effect.GaussianBlur;

public class SnakeScene {

    private static final int CELL_SIZE = 24;

    private final BorderPane view = new BorderPane();
    private final SnakeGame game;
    private final App app;

    private final Canvas canvas = new Canvas(
        SnakeGame.GRID_SIZE * CELL_SIZE,
        SnakeGame.GRID_SIZE * CELL_SIZE
    );

    private final Label status = new Label("Use arrow keys to move");
    private final Label scoreLabel = new Label("Score: 0");
    private final Label gameOverLabel = new Label("Game Over!");
    private final Label pauseLabel = new Label("PAUSED");
    private final Button replayButton = new Button("Play Again");
    private final VBox gameOverMenu = new VBox(15, gameOverLabel , replayButton);
    private Timeline timeline;
    private boolean paused = false;

    // Constructor
    public SnakeScene(App app, SnakeGame game) {
        this.game = game;
        this.app = app;

        // StackPane allows text to appear over the game board
        StackPane gameBoard = new StackPane();

        gameOverMenu.setAlignment(Pos.CENTER);
        gameOverMenu.setVisible(false);
        gameOverLabel.setStyle(
            "-fx-font-size: 100px;" +
            "-fx-text-fill: red"
        );
        pauseLabel.setStyle(
            "-fx-font-size: 100px;" +
            "-fx-text-fill: rgba(46, 142, 144, 0.6)"
        );

        gameBoard.getChildren().addAll(canvas, gameOverMenu, pauseLabel);
        pauseLabel.setVisible(false);

        view.setCenter(gameBoard);
        view.setBottom(status);
        view.setTop(scoreLabel);

        // Allow keyboard input
        view.setFocusTraversable(true);
        canvas.setOnMouseClicked(event -> view.requestFocus());

        view.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {

        if (paused && event.getCode() != javafx.scene.input.KeyCode.ESCAPE) {
        event.consume();
        return;
    }

         switch (event.getCode()) {
                case UP -> {
                    game.changeDirection(SnakeGame.Direction.UP);
                    event.consume();
                }
                case DOWN -> game.changeDirection(SnakeGame.Direction.DOWN);
                case LEFT -> game.changeDirection(SnakeGame.Direction.LEFT);
                case RIGHT -> game.changeDirection(SnakeGame.Direction.RIGHT);
                case ENTER -> {
                    if(game.isOver()){
                        replayButton.fire();
                        event.consume();
                    }
                }
                case ESCAPE ->{
                    if(!game.isOver()){
                        paused = !paused;

                        if(paused){
                            canvas.setEffect(new GaussianBlur(5));
                            timeline.pause();
                            pauseLabel.setVisible(true);
                        } else {
                            canvas.setEffect(null);
                            timeline.play();
                            pauseLabel.setVisible(false);
                        }
                    }
                    event.consume();
                }
                default -> {}
            }
        });

        // Move the snake every ... milliseconds
        timeline = new Timeline(
            new KeyFrame(Duration.millis(150), event -> updateGame())
        );
        //keeps updating until gameover
        timeline.setCycleCount(Timeline.INDEFINITE);

        replayButton.setOnAction(event -> {
            game.reset();

            paused = false;
            pauseLabel.setVisible(false);
            canvas.setEffect(null);

            scoreLabel.setText("Score: 0");
            status.setText("Use arrow keys to move");

            gameOverMenu.setVisible(false);
            draw();
            timeline.playFromStart();

            Platform.runLater(() -> view.requestFocus());
        });

        // Start when the Snake view is displayed and stops when out of focus
        view.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(() -> view.requestFocus());

                if (!game.isOver()) {
                    timeline.play();
                }
            } else {
                timeline.stop();
            }
        });

        draw();
    }

    // update every 200ms
    private void updateGame() {
        game.move();
        scoreLabel.setText("Score: " + game.getScore());
        draw();

        if (game.isOver()) {
    timeline.stop();

    // Submit the player final score
    app.submitScore("Snake", game.getScore());

    gameOverMenu.setVisible(true);
    status.setText("Game Over!");
}
    }

    // Draw the game board and snake
    private void draw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        int boardSize = SnakeGame.GRID_SIZE * CELL_SIZE;

        // Draw background
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, boardSize, boardSize);

        // Draw the snake
        gc.setFill(Color.GREEN);

        for (SnakeGame.Position position : game.getSnake()) {
            gc.fillOval(
                position.x() * CELL_SIZE,
                position.y() * CELL_SIZE,
                CELL_SIZE - 1,
                CELL_SIZE - 1
            );
        }

        // Draw the border
        gc.setStroke(Color.GRAY);
        gc.strokeRect(0, 0, boardSize, boardSize);

        SnakeGame.Position food = game.getFood();

        if(food != null){
            gc.setFill(Color.BLACK);

            gc.fillOval(
                food.x() * CELL_SIZE,
                food.y() * CELL_SIZE,
                CELL_SIZE - 2,
                CELL_SIZE - 2
            );
        }
    }

    public Node getView() {
        return view;
    }
}
