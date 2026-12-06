package com.gamemanager.games.connectfour;

import java.util.ArrayList;
import java.util.List;

import com.gamemanager.App;
import com.gamemanager.games.connectfour.ConnectFourPlayer.Controls;
import com.gamemanager.model.HighScore;
import com.gamemanager.storage.HighScoreStorage;

import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

public class ConnectFourScene {

    private static final double CELL_SIZE = 60;
    private static final double TOKEN_RADIUS = 24;
    private static final double HOLE_RADIUS = 26;
    private static final double ARROW_ROW_HEIGHT = CELL_SIZE;
    private static final double BOARD_WIDTH = Board.COLS * CELL_SIZE;
    private static final double BOARD_HEIGHT = Board.ROWS * CELL_SIZE;
    private static final Duration DROP_TIME_PER_ROW = Duration.millis(70);

    private static final Color BOARD_COLOR = Color.web("#1d4ed8");
    private static final Color RED_COLOR = Color.web("#d62828");
    private static final Color YELLOW_COLOR = Color.web("#f4c430");
    private static final Color HIGHLIGHT_COLOR = Color.LIMEGREEN;

    private static final String CONTROLS_HINT =
        "Player 1 (Mouse): hover a column and click to drop.    "
        + "Player 2 (Keyboard): Left/Right to aim, Enter to drop.";

    private final App app;
    private final ConnectFourGame game;
    private final BorderPane view = new BorderPane();

    private final Label turnLabel = new Label();
    private final Label statusLabel = new Label(CONTROLS_HINT);
    private final Pane boardPane = new Pane();
    private final Pane tokenLayer = new Pane();
    private final Pane highlightLayer = new Pane();
    private final Polygon arrow = new Polygon(-18, 0, 18, 0, 0, 24);

    private final Label resultLabel = new Label();
    private final Button replayButton = new Button("Play Again");
    private final VBox gameOverMenu = new VBox(15, resultLabel, replayButton);

    private int mouseColumn = Board.COLS / 2;
    private int keyboardColumn = Board.COLS / 2;
    private boolean animating = false;

    public ConnectFourScene(App app, ConnectFourGame game) {
        this.app = app;
        this.game = game;
        buildLayout();
        wireInput();
        refresh();
    }

    public Node getView() {
        return view;
    }

    private void buildLayout() {
        turnLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        VBox top = new VBox(6, turnLabel);
        top.setAlignment(Pos.CENTER);
        top.setPadding(new Insets(12));
        view.setTop(top);

        arrow.setStroke(Color.BLACK);
        highlightLayer.setMouseTransparent(true);
        boardPane.getChildren().addAll(buildFrame(), tokenLayer, highlightLayer, arrow);
        boardPane.setPrefSize(BOARD_WIDTH, ARROW_ROW_HEIGHT + BOARD_HEIGHT);
        boardPane.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        resultLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: white;");
        resultLabel.setTextAlignment(TextAlignment.CENTER);
        gameOverMenu.setAlignment(Pos.CENTER);
        gameOverMenu.setStyle("-fx-background-color: rgba(0, 0, 0, 0.45);");
        gameOverMenu.setVisible(false);
        replayButton.setOnAction(e -> restart());

        view.setCenter(new StackPane(boardPane, gameOverMenu));

        statusLabel.setPadding(new Insets(12));
        BorderPane.setAlignment(statusLabel, Pos.CENTER);
        view.setBottom(statusLabel);
    }

    private Pane buildFrame() {
        Pane frame = new Pane();
        Rectangle background = new Rectangle(0, ARROW_ROW_HEIGHT, BOARD_WIDTH, BOARD_HEIGHT);
        background.setFill(BOARD_COLOR);
        frame.getChildren().add(background);
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                frame.getChildren().add(new Circle(centerX(col), centerY(row), HOLE_RADIUS, Color.WHITE));
            }
        }
        return frame;
    }

    private void wireInput() {
        boardPane.setOnMouseMoved(e -> {
            mouseColumn = columnAt(e.getX());
            updateArrow();
        });
        boardPane.setOnMouseClicked(e -> {
            view.requestFocus();
            tryDrop(columnAt(e.getX()), Controls.MOUSE);
        });

        view.setFocusTraversable(true);
        view.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            switch (event.getCode()) {
                case LEFT -> moveKeyboardColumn(-1);
                case RIGHT -> moveKeyboardColumn(1);
                case ENTER -> {
                    if (game.isOver()) {
                        replayButton.fire();
                    } else {
                        tryDrop(keyboardColumn, Controls.KEYBOARD);
                    }
                }
                default -> {
                    return;
                }
            }
            event.consume();
        });

        view.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(() -> view.requestFocus());
            }
        });
    }

    private void moveKeyboardColumn(int step) {
        if (animating || !game.isTurnOf(Controls.KEYBOARD)) return;
        keyboardColumn = Math.max(0, Math.min(Board.COLS - 1, keyboardColumn + step));
        updateArrow();
    }

    private void tryDrop(int col, Controls input) {
        if (animating || !game.isTurnOf(input)) return;
        if (!game.dropToken(col, input)) {
            statusLabel.setText("That column is full. Pick another one.");
            return;
        }
        statusLabel.setText(CONTROLS_HINT);
        animateDrop(game.getLastMove());
    }

    private void refresh() {
        ConnectFourPlayer current = game.getCurrentPlayer();
        if (game.isOver()) {
            turnLabel.setText("Game over");
            turnLabel.setGraphic(null);
        } else {
            turnLabel.setText(current.getDisplayName() + " Turn");
            turnLabel.setGraphic(new Circle(9, colorOf(current.getToken())));
        }
        updateArrow();
    }

    private void updateArrow() {
        boolean show = !game.isOver() && !animating;
        arrow.setVisible(show);
        if (!show) return;
        ConnectFourPlayer current = game.getCurrentPlayer();
        int col = current.getControls() == Controls.MOUSE ? mouseColumn : keyboardColumn;
        arrow.setFill(colorOf(current.getToken()));
        arrow.setLayoutX(centerX(col));
        arrow.setLayoutY(ARROW_ROW_HEIGHT / 2 - 12);
    }

    private void animateDrop(Board.Position slot) {
        Circle token = new Circle(TOKEN_RADIUS, colorOf(game.getTokenAt(slot.row(), slot.col())));
        token.setCenterX(centerX(slot.col()));
        token.setCenterY(ARROW_ROW_HEIGHT / 2);
        tokenLayer.getChildren().add(token);

        animating = true;
        updateArrow();

        TranslateTransition drop = new TranslateTransition(DROP_TIME_PER_ROW.multiply(slot.row() + 1), token);
        drop.setToY(centerY(slot.row()) - ARROW_ROW_HEIGHT / 2);
        drop.setInterpolator(Interpolator.EASE_IN);
        drop.setOnFinished(e -> {
            animating = false;
            refresh();
            if (game.isOver()) showGameOver();
        });
        drop.play();
    }

    private void showGameOver() {
        for (Board.Position slot : game.getWinningLine()) {
            Circle ring = new Circle(centerX(slot.col()), centerY(slot.row()), HOLE_RADIUS - 2);
            ring.setFill(Color.TRANSPARENT);
            ring.setStroke(HIGHLIGHT_COLOR);
            ring.setStrokeWidth(5);
            highlightLayer.getChildren().add(ring);
        }

        String result = game.isDraw()
            ? "It's a draw!"
            : game.getWinner().getDisplayName() + " wins!";
        resultLabel.setText(result + "\nScore: " + game.getScore());
        statusLabel.setText(result);
        gameOverMenu.setVisible(true);
        recordHighScore();
    }

    private void restart() {
        game.reset();
        tokenLayer.getChildren().clear();
        highlightLayer.getChildren().clear();
        mouseColumn = Board.COLS / 2;
        keyboardColumn = Board.COLS / 2;
        statusLabel.setText(CONTROLS_HINT);
        gameOverMenu.setVisible(false);
        refresh();

        Platform.runLater(() -> view.requestFocus());
    }

    private void recordHighScore() {
        if (app.getCurrentUser() == null) return;
        HighScoreStorage storage = new HighScoreStorage();
        List<HighScore> scores = new ArrayList<>(storage.loadScores());
        scores.add(new HighScore(app.getCurrentUser().getUsername(), game.getName(), game.getScore()));
        storage.saveScores(scores);
    }

    private int columnAt(double x) {
        return Math.max(0, Math.min(Board.COLS - 1, (int) (x / CELL_SIZE)));
    }

    private double centerX(int col) {
        return col * CELL_SIZE + CELL_SIZE / 2;
    }

    private double centerY(int row) {
        return ARROW_ROW_HEIGHT + row * CELL_SIZE + CELL_SIZE / 2;
    }

    private Color colorOf(Token token) {
        return switch (token) {
            case RED -> RED_COLOR;
            case YELLOW -> YELLOW_COLOR;
        };
    }
}
