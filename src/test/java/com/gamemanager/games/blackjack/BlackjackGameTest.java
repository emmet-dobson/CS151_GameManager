package com.gamemanager.games.blackjack;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class BlackjackGameTest {

    private BlackjackGame newGame() {
        return new BlackjackGame("Tester", new Random(42));   // fixed seed = repeatable cards
    }

    /** Human always stands; computers and dealer play themselves until the round ends. */
    private void playRoundStanding(BlackjackGame game, int bet) {
        game.placeBet(bet);
        Player human = game.getPlayers().get(0);
        for (int i = 0; i < 100 && game.getPhase() != Phase.ROUND_OVER; i++) {
            if (game.getPhase() == Phase.PLAYER_TURN && game.getCurrentPlayer() == human) {
                game.stand();
            } else {
                game.playNextStep();
            }
        }
    }

    @Test
    void betDealsTwoCardsToEveryoneAndStartsPlayerTurn() {
        BlackjackGame game = newGame();
        game.placeBet(100);

        assertEquals(Phase.PLAYER_TURN, game.getPhase());
        for (Player p : game.getPlayers()) {
            assertEquals(2, p.getHand().getCards().size());
        }
        assertEquals(2, game.getDealer().getHand().getCards().size());
    }

    @Test
    void invalidBetIsIgnored() {
        BlackjackGame game = newGame();
        game.placeBet(0);
        assertEquals(Phase.BETTING, game.getPhase());

        game.placeBet(5000);   // more than the 1000 starting balance
        assertEquals(Phase.BETTING, game.getPhase());
    }

    @Test
    void standPassesTurnToFirstComputerPlayer() {
        BlackjackGame game = newGame();
        game.placeBet(100);
        game.stand();

        assertEquals("CPU 1", game.getCurrentPlayer().getName());
    }

    @Test
    void humanCannotActDuringComputerTurn() {
        BlackjackGame game = newGame();
        game.placeBet(100);
        game.stand();                        // now it's Player 1's turn
        int cardsBefore = game.getPlayers().get(1).getHand().getCards().size();

        game.hit();                          // should be ignored

        assertEquals(cardsBefore, game.getPlayers().get(1).getHand().getCards().size());
    }

    @Test
    void humanBalanceChangesByExactlyTheBetOrNotAtAll() {
        BlackjackGame game = newGame();
        playRoundStanding(game, 100);

        int balance = game.getPlayers().get(0).getBalance();
        assertTrue(balance == 900 || balance == 1000 || balance == 1100,
            "Unexpected balance: " + balance);
        assertEquals(Phase.ROUND_OVER, game.getPhase());
    }

    @Test
    void nextRoundKeepsMoneyAndReturnsToBetting() {
        BlackjackGame game = newGame();
        playRoundStanding(game, 100);
        int balanceAfterRound = game.getPlayers().get(0).getBalance();

        game.nextRound();

        assertEquals(Phase.BETTING, game.getPhase());
        assertEquals(balanceAfterRound, game.getPlayers().get(0).getBalance());
    }

    @Test
    void resetRestoresStartingBalances() {
        BlackjackGame game = newGame();
        playRoundStanding(game, 100);

        game.reset();

        assertEquals(Phase.BETTING, game.getPhase());
        for (Player p : game.getPlayers()) {
            assertEquals(1000, p.getBalance());
        }
    }
}