package com.gamemanager.games.connectfour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.gamemanager.games.connectfour.ConnectFourPlayer.Controls;

class ConnectFourGameTest {

    private void play(ConnectFourGame game, int... columns) {
        for (int col : columns) {
            game.dropToken(col);
        }
    }

    private void fillColumn(ConnectFourGame game, int col, int count) {
        for (int i = 0; i < count; i++) {
            game.dropToken(col);
        }
    }

    @Test
    void newGameStartsWithMousePlayer() {
        ConnectFourGame game = new ConnectFourGame();

        assertEquals(Controls.MOUSE, game.getCurrentPlayer().getControls());
        assertEquals(Token.RED, game.getCurrentPlayer().getToken());
        assertFalse(game.isOver());
        assertEquals(0, game.getScore());
    }

    @Test
    void turnsAlternateAfterEachDrop() {
        ConnectFourGame game = new ConnectFourGame();
        game.dropToken(0);
        assertEquals(Controls.KEYBOARD, game.getCurrentPlayer().getControls());

        game.dropToken(1);
        assertEquals(Controls.MOUSE, game.getCurrentPlayer().getControls());
    }

    @Test
    void inputFromWrongPlayerIsIgnored() {
        ConnectFourGame game = new ConnectFourGame();

        assertFalse(game.dropToken(0, Controls.KEYBOARD));
        assertNull(game.getTokenAt(Board.ROWS - 1, 0));

        assertTrue(game.dropToken(0, Controls.MOUSE));
        assertFalse(game.dropToken(1, Controls.MOUSE));
        assertTrue(game.dropToken(1, Controls.KEYBOARD));
    }

    @Test
    void fullColumnDoesNotUseUpTheTurn() {
        ConnectFourGame game = new ConnectFourGame();
        play(game, 0, 0, 0, 0, 0, 0);

        assertFalse(game.dropToken(0));
        assertEquals(Controls.MOUSE, game.getCurrentPlayer().getControls());
    }

    @Test
    void verticalWinEndsGameAndScores() {
        ConnectFourGame game = new ConnectFourGame();
        play(game, 0, 1, 0, 1, 0, 1, 0);

        assertTrue(game.isOver());
        assertFalse(game.isDraw());
        assertEquals(Controls.MOUSE, game.getWinner().getControls());
        assertEquals(4, game.getWinningLine().size());
        assertEquals(100 + 10 * 35, game.getScore());
    }

    @Test
    void noMovesAfterGameOver() {
        ConnectFourGame game = new ConnectFourGame();
        play(game, 0, 1, 0, 1, 0, 1, 0);

        assertFalse(game.dropToken(2));
        assertNull(game.getTokenAt(Board.ROWS - 1, 2));
    }

    @Test
    void fullBoardWithoutWinnerIsADraw() {
        ConnectFourGame game = new ConnectFourGame();
        fillColumn(game, 0, 6);
        fillColumn(game, 1, 1);
        fillColumn(game, 2, 6);
        fillColumn(game, 3, 6);
        fillColumn(game, 1, 5);
        fillColumn(game, 4, 6);
        fillColumn(game, 5, 1);
        fillColumn(game, 6, 6);
        assertFalse(game.isOver());
        fillColumn(game, 5, 5);

        assertTrue(game.isOver());
        assertTrue(game.isDraw());
        assertNull(game.getWinner());
        assertEquals(50, game.getScore());
    }

    @Test
    void resetClearsBoardAndWinner() {
        ConnectFourGame game = new ConnectFourGame();
        play(game, 0, 1, 0, 1, 0, 1, 0);
        game.reset();

        assertFalse(game.isOver());
        assertNull(game.getWinner());
        assertNull(game.getLastMove());
        assertNull(game.getTokenAt(Board.ROWS - 1, 0));
        assertEquals(Controls.MOUSE, game.getCurrentPlayer().getControls());
        assertEquals(0, game.getScore());
    }
}
