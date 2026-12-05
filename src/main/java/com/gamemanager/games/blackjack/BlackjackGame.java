package com.gamemanager.games.blackjack;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.gamemanager.games.AbstractGame;

/** Blackjack rules and state. No JavaFX here. */
public class BlackjackGame extends AbstractGame {

    private static final int STARTING_BALANCE = 1000; // Default starting balance for players
    private static final int COMPUTER_BET = 10;

    private final Deck deck;
    private final Player human;
    private final List<Player> players;
    private final Dealer dealer;
    private final Random random;
    private final List<String> messages = new ArrayList<>();

    private Phase currentPhase = Phase.BETTING;
    private int turnIndex = 0; // Index to track whose turn it is

   public BlackjackGame() {
    this(new Random());
}

/** Package-private so tests can pass a Random with a fixed seed. */
BlackjackGame(Random random) {
    super("Blackjack");
    this.random = random;
    this.deck = new Deck();
    this.human = new Player("Player", STARTING_BALANCE);
    this.players = List.of(
        human,
        new ComputerPlayer("CPU 1", STARTING_BALANCE, new AggressiveStrategy(random)),
        new ComputerPlayer("CPU 2", STARTING_BALANCE, new CautiousStrategy())
    );
    this.dealer = new Dealer();
    setScore(0);
}

    
    // -------- Human player actions --------

    public void placeBet(int amount) {
        if (currentPhase != Phase.BETTING) return; // Only allow betting in the betting phase
        if (amount <= 0 || amount > human.getBalance()) {
            messages.add("Invalid bet.");
            return;
        }
        human.setBet(amount);
        messages.add(human.getName() + " placed a bet of " + amount);
        for (Player player : players) {
            if (player != human) {
                player.setBet(Math.min(COMPUTER_BET, player.getBalance()));
                messages.add(player.getName() + " placed a bet of " + player.getBet());
            }
        }
        dealRound();
    }

    public void hit() {
        if (currentPhase != Phase.PLAYER_TURN || isComputerTurn()) return; // Only allow hitting during the player's turn
        doHit();
    }

    public void stand() {
        if (currentPhase != Phase.PLAYER_TURN || isComputerTurn()) return; // Only allow standing during the player's turn
        doStand();
    }

    // -------- Automation (called by scene) --------

    public void playNextStep() {
        if (currentPhase == Phase.PLAYER_TURN && isComputerTurn()) {
            ComputerPlayer cpu = (ComputerPlayer) currentPlayer();
            DecisionContext context = new DecisionContext(
                cpu.getHand(), dealer.getUpCard(), cpu.getBalance(), cpu.getBet());
            if (cpu.wantsHit(context)) doHit(); else doStand();
        } else if (currentPhase == Phase.DEALER_TURN) {
            if (dealer.wantsHit()) {
                dealer.addCard(deck.draw());
                if (dealer.getHandValue() > 21) {
                    messages.add("Dealer busts!");
                    settle();
                }
            } else {
                messages.add("Dealer stands.");
                settle();
            }
        }
    }

    // -------- Round Flow --------

    public void nextRound() {
        if (currentPhase != Phase.ROUND_OVER) return; // Only allow starting a new round after the previous round is over
        for (Player p : players) p.clearHand();
        dealer.clearHand();
        deck.reset();
        messages.clear();
        currentPhase = Phase.BETTING;
        turnIndex = 0;
    }

    private void dealRound() {
        messages.clear();
        for (int i = 0; i < 2; i++) {
            for (Player p : players) p.addCard(deck.draw());
            dealer.addCard(deck.draw());
        }
        turnIndex = 0;
        currentPhase = Phase.PLAYER_TURN;
    }

    private void doHit() {
        Player current = currentPlayer();
        current.addCard(deck.draw());
        messages.add(current.getName() + " hits.");
        if (current.getHandValue() > 21) {
            messages.add(current.getName() + " busts!");
            nextTurn();
        }
    }

    private void doStand() {
        messages.add(currentPlayer().getName() + " stands.");
        nextTurn();
    }

    private void nextTurn() {
        turnIndex++;
        if (turnIndex >= players.size()) {
            currentPhase = Phase.DEALER_TURN;
        }
    }

    private void settle() {
        int dealerValue = dealer.getHandValue();
        for (Player p : players) {
            int handValue = p.getHandValue();
            int change = 0;
            if (handValue > 21) {
                change = -p.getBet();
                messages.add(p.getName() + " loses " + p.getBet());
            } else if (dealerValue > 21 || handValue > dealerValue) {
                change = p.getBet();
                messages.add(p.getName() + " wins " + p.getBet());
            } else if (handValue < dealerValue) {
                change = -p.getBet();
                messages.add(p.getName() + " loses " + p.getBet());
            } else {
                messages.add(p.getName() + " pushes.");
            }
            p.adjustBalance(change);
        }
        setScore(human.getBalance() - STARTING_BALANCE);
        currentPhase = Phase.ROUND_OVER;
    }

    // -------- Utility Methods --------

    private Player currentPlayer() {
        return players.get(turnIndex);
    }

    private boolean isComputerTurn() {
        return currentPlayer() instanceof ComputerPlayer;
    }

    

    // -------- Getters for UI --------

    public Phase getPhase() {
        return currentPhase;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Dealer getDealer() {
        return dealer;
    }

    public List<String> getMessages() {
        return List.copyOf(messages);
    }

    public Card getDealerUpCard() {
        return dealer.getUpCard();
    }

    public Player getCurrentPlayer() {
        return currentPlayer();
    }

    public void setHumanName(String name) {
        human.setName(name);
    }

    // -------- Game Interface --------

    @Override
    public boolean isOver() {
        return human.getBalance() <= 0;
    }

    @Override
    public void reset() {
        for (Player p : players) {
            p.setBalance(STARTING_BALANCE);
            p.clearHand();
        }
        dealer.clearHand();
        deck.reset();
        messages.clear();
        turnIndex = 0;
        currentPhase = Phase.BETTING;
        setScore(0);
    }
}