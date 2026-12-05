package com.gamemanager.games.blackjack;

import java.util.List;

import com.gamemanager.App;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;


/** Blackjack table. Draws the game's state and forwards button clicks to it. */
public class BlackjackScene {

    private static final int[] BET_AMOUNTS = {10, 50, 100, 500};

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
    private final TextField betInput = new TextField();
    private final Label betErrorLabel = new Label();
    private final Label scoreLabel = new Label();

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
        scoreLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        ScrollPane statusScroll = new ScrollPane(statusLabel);
        statusScroll.setFitToWidth(true);
        statusScroll.setPrefHeight(90);
        statusScroll.setMinHeight(90);
        statusScroll.setMaxHeight(90);
        VBox top = new VBox(8, turnLabel, scoreLabel, statusScroll);
        top.setPadding(new Insets(12));
        view.setTop(top);
        ScrollPane tableScroll = new ScrollPane(tableBox);
        tableScroll.setFitToWidth(true);
        view.setCenter(tableScroll);

        tableBox.setAlignment(Pos.CENTER);
        tableBox.setPadding(new Insets(12));

        for (int amount : BET_AMOUNTS) {
            Button bet = new Button("Bet " + amount);
            bet.setOnAction(e -> {
                game.placeBet(amount);
                runAutomation();
            });
            betBox.getChildren().add(bet);
        }
        betBox.setAlignment(Pos.CENTER);

        betInput.setPromptText("Amount");
        betInput.setPrefWidth(90);
        Button placeCustomBet = new Button("Place Bet");
        placeCustomBet.setOnAction(e -> {
            try {
                int amount = Integer.parseInt(betInput.getText().trim());
                betErrorLabel.setText("");
                betInput.clear();
                game.placeBet(amount);
            } catch (NumberFormatException ex) {
                betErrorLabel.setText("Enter a whole number.");
            }
            runAutomation();
        });
        betBox.getChildren().addAll(betInput, placeCustomBet);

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

        VBox bottom = new VBox(10, betBox, betErrorLabel, actions);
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
        scoreLabel.setText("Score: " + game.getScore());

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
        boolean isDealer = player instanceof Dealer;

        Label name = new Label(player.getName());
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        FlowPane cards = new FlowPane(6, 6);
        cards.setPrefWrapLength(3 * 66);   // three cards per row, then wrap to the next row
        List<Card> hand = player.getHand().getCards();
        for (int i = 0; i < hand.size(); i++) {
            boolean hidden = hideHoleCard && isDealer && i == 1;
            cards.getChildren().add(cardView(hidden ? null : hand.get(i)));
        }

        String valueText = (hideHoleCard && isDealer)
            ? "Value: ?"
            : "Value: " + player.getHand().getValue();
        Label value = new Label(valueText);

        VBox panel = new VBox(8, name, cards, value);
        if (!isDealer) {
            // The dealer's money stays hidden from the player.
            panel.getChildren().add(new Label("Balance: " + player.getBalance()
                + "   Bet: " + player.getBet()));
        }
        panel.setPadding(new Insets(10));
        panel.setMinWidth(180);
        panel.setStyle(active
            ? "-fx-border-color: gold; -fx-border-width: 3; -fx-border-radius: 6;"
            : "-fx-border-color: gray; -fx-border-width: 1; -fx-border-radius: 6;");
        return panel;
    }

    /** A face-up card image, or the card back when card is null. */
    private Node cardView(Card card) {
        String file = (card == null) ? "BACK" : card.getRank().name() + "_" + card.getSuit().name();
        Image image = new Image(getClass().getResourceAsStream("/images/cards/" + file + ".png"));
        ImageView view = new ImageView(image);
        view.setFitWidth(70);
        view.setFitHeight(100);
        view.setPreserveRatio(false);
        return view;    
    }

    private String rankSymbol(Rank rank) {
        return switch (rank) {
            case ACE -> "A";
            case JACK -> "J";
            case QUEEN -> "Q";
            case KING -> "K";
            default -> String.valueOf(rank.getBaseValue());
        };
    }

    private String suitSymbol(Suit suit) {
        return switch (suit) {
            case SPADES -> "♠";
            case HEARTS -> "♥";
            case DIAMONDS -> "♦";
            case CLUBS -> "♣";
        };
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