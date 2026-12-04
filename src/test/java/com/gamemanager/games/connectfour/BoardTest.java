package com.gamemanager.games.connectfour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class BoardTest {

    @Test
    void tokensStackFromTheBottomRow() {
        Board board = new Board();

        assertEquals(Board.ROWS - 1, board.drop(3, Token.RED));
        assertEquals(Board.ROWS - 2, board.drop(3, Token.YELLOW));
        assertEquals(Token.RED, board.getToken(Board.ROWS - 1, 3));
        assertEquals(Token.YELLOW, board.getToken(Board.ROWS - 2, 3));
    }

    @Test
    void fullColumnRejectsDrops() {
        Board board = new Board();
        for (int i = 0; i < Board.ROWS; i++) {
            board.drop(0, Token.RED);
        }

        assertFalse(board.canDrop(0));
        assertEquals(-1, board.drop(0, Token.YELLOW));
    }

    @Test
    void outOfRangeColumnsAreRejected() {
        Board board = new Board();

        assertFalse(board.canDrop(-1));
        assertFalse(board.canDrop(Board.COLS));
        assertNull(board.getToken(-1, 0));
    }

    @Test
    void detectsHorizontalWin() {
        Board board = new Board();
        for (int col = 0; col < 4; col++) {
            board.drop(col, Token.RED);
        }

        List<Board.Position> line = board.findWinningLine();
        assertEquals(4, line.size());
    }

    @Test
    void detectsVerticalWin() {
        Board board = new Board();
        for (int i = 0; i < 4; i++) {
            board.drop(6, Token.YELLOW);
        }

        assertEquals(4, board.findWinningLine().size());
    }

    @Test
    void detectsDiagonalWin() {
        Board board = new Board();
        for (int col = 0; col < 4; col++) {
            for (int i = 0; i < col; i++) {
                board.drop(col, Token.YELLOW);
            }
            board.drop(col, Token.RED);
        }

        List<Board.Position> line = board.findWinningLine();
        assertEquals(4, line.size());
        assertTrue(line.contains(new Board.Position(Board.ROWS - 4, 3)));
    }

    @Test
    void threeInARowIsNotAWin() {
        Board board = new Board();
        for (int col = 0; col < 3; col++) {
            board.drop(col, Token.RED);
        }

        assertTrue(board.findWinningLine().isEmpty());
    }

    @Test
    void clearEmptiesTheBoard() {
        Board board = new Board();
        board.drop(0, Token.RED);
        board.clear();

        assertNull(board.getToken(Board.ROWS - 1, 0));
        assertEquals(Board.ROWS * Board.COLS, board.getEmptySlots());
    }
}
