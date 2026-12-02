package com.gamemanager.games.blackjack;

import java.util.List;

import com.gamemanager.App;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Blackjack table. Draws the game's state and forwards button clicks to it. */
public class BlackjackScene {

    private static final int[] BET_AMOUNTS = {1, 5, 25, 50};

    private final App app;
    private final BlackjackGame game;
    private final BorderPane view = new BorderPane();

    private final Label turnLabel = new Label();
    private final Label statusLabel = new Label();
    private final HBox tableBox = new HBox(16);
    private final HBox betBox = new HBox(8);
    private final Button hitButton = new Button("Hit");
    private final Button standButton = new Button("Stand");
    private final Button nextRoundButton = new Button("Next Round");

    public BlackjackScene(App app, BlackjackGame game) {
        this.app = app;
        this.game = game;
        buildLayout();
        refresh();
    }

    public Node getView() {
        return view;
    }

    private void buildLayout() {
        turnLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        statusLabel.setWrapText(true);
        VBox top = new VBox(8, turnLabel, statusLabel);
        top.setPadding(new Insets(12));
        view.setTop(top);

        tableBox.setAlignment(Pos.CENTER);
        tableBox.setPadding(new Insets(12));
        view.setCenter(tableBox);

        for (int amount : BET_AMOUNTS) {
            Button bet = new Button("Bet " + amount);
            bet.setOnAction(e -> {
                game.placeBet(amount);
                runAutomation();
            });
            betBox.getChildren().add(bet);
        }
        betBox.setAlignment(Pos.CENTER);

        hitButton.setOnAction(e -> {
            game.hit();
            runAutomation();
        });
        standButton.setOnAction(e -> {
            game.stand();
            runAutomation();
        });
        nextRoundButton.setOnAction(e -> {
            game.nextRound();
            runAutomation();
        });

        HBox actions = new HBox(10, hitButton, standButton, nextRoundButton);
        actions.setAlignment(Pos.CENTER);

        VBox bottom = new VBox(10, betBox, actions);
        bottom.setAlignment(Pos.CENTER);
        bottom.setPadding(new Insets(12));
        view.setBottom(bottom);
    }

    /** Redraws everything from the game's current state. */
    private void refresh() {
        Phase phase = game.getPhase();
        boolean humanTurn = isHumanTurn();
        boolean automated = needsAutomation();

        turnLabel.setText(turnText(phase));

        List<String> messages = game.getMessages();
        int from = Math.max(0, messages.size() - 6);
        statusLabel.setText(String.join("\n", messages.subList(from, messages.size())));

        hitButton.setDisable(!humanTurn);
        standButton.setDisable(!humanTurn);
        nextRoundButton.setDisable(phase != Phase.ROUND_OVER || automated || game.isOver());

        boolean canBet = phase == Phase.BETTING && !game.isOver();
        for (Node node : betBox.getChildren()) {
            node.setDisable(!canBet);
        }

        renderTable();
    }

    private void renderTable() {
        tableBox.getChildren().clear();
        Phase phase = game.getPhase();
        for (Player player : game.getPlayers()) {
            tableBox.getChildren().add(buildPanel(player, false, isActive(player)));
        }
        boolean dealerActive = phase == Phase.DEALER_TURN;
        boolean holeCardHidden = phase != Phase.DEALER_TURN && phase != Phase.ROUND_OVER;
        tableBox.getChildren().add(buildPanel(game.getDealer(), holeCardHidden, dealerActive));
    }

    private VBox buildPanel(Player player, boolean hideHoleCard, boolean active) {
        Label name = new Label(player.getName());
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        HBox cards = new HBox(6);
        List<Card> hand = player.getHand().getCards();
        for (int i = 0; i < hand.size(); i++) {
            boolean hidden = hideHoleCard && player instanceof Dealer && i == 1;
            cards.getChildren().add(cardView(hidden ? null : hand.get(i)));
        }

        String valueText = (hideHoleCard && player instanceof Dealer)
            ? "Value: ?"
            : "Value: " + player.getHand().getValue();
        Label money = new Label("Balance: " + player.getBalance() + "   Bet: " + player.getBet());
        Label value = new Label(valueText);

        VBox panel = new VBox(8, name, cards, value, money);
        panel.setPadding(new Insets(10));
        panel.setMinWidth(180);
        panel.setStyle(active
            ? "-fx-border-color: gold; -fx-border-width: 3; -fx-border-radius: 6;"
            : "-fx-border-color: gray; -fx-border-width: 1; -fx-border-radius: 6;");
        return panel;
    }

    /** A face-up card, or a face-down card when card is null. */
    private Label cardView(Card card) {
        Label label = new Label(card == null ? "?" : card.getRank() + "\n" + card.getSuit());
        label.setMinSize(70, 90);
        label.setAlignment(Pos.CENTER);
        if (card == null) {
            label.setStyle("-fx-background-color: #3a6ea5; -fx-text-fill: white;"
                + " -fx-border-color: black; -fx-border-radius: 4; -fx-background-radius: 4;");
        } else {
            label.setStyle("-fx-background-color: white; -fx-text-fill: black;"
                + " -fx-border-color: black; -fx-border-radius: 4; -fx-background-radius: 4;");
        }
        return label;
    }

    private String turnText(Phase phase) {
        if (game.isOver()) {
            return "Out of money. Go to the main menu to start over.";
        }
        return switch (phase) {
            case BETTING -> "Place your bet";
            case PLAYER_TURN -> isHumanTurn()
                ? "Your turn: Hit or Stand"
                : game.getCurrentPlayer().getName() + "'s turn";
            case DEALER_TURN -> "Dealer's turn";
            case ROUND_OVER -> "Round over";
			default -> throw new IllegalArgumentException("Unexpected value: " + phase);
        };
    }

    private boolean isHumanTurn() {
        return game.getPhase() == Phase.PLAYER_TURN && game.getCurrentPlayer() == game.getPlayers().get(0);
    }

    private boolean isActive(Player player) {
        return game.getPhase() == Phase.PLAYER_TURN && game.getCurrentPlayer() == player;
    }

    /** True while the game is waiting on a computer player or the dealer. */
    private boolean needsAutomation() {
        Phase phase = game.getPhase();
        return phase == Phase.DEALER_TURN || (phase == Phase.PLAYER_TURN && !isHumanTurn());
    }

    /** Plays one computer step every 0.8 seconds, refreshing the table after each one. */
    private void runAutomation() {
        refresh();
        if (!needsAutomation()) return;
        PauseTransition pause = new PauseTransition(Duration.seconds(0.8));
        pause.setOnFinished(e -> {
            game.playNextStep();
            runAutomation();
        });
        pause.play();
    }
}