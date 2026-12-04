package com.gamemanager.games.connectfour;

import java.util.Arrays;
import java.util.List;

public class Board {

    public static final int ROWS = 6;
    public static final int COLS = 7;

    public record Position(int row, int col) {}

    private final Token[][] grid = new Token[ROWS][COLS];
    private int tokenCount;

    public boolean canDrop(int col) {
        return col >= 0 && col < COLS && grid[0][col] == null;
    }

    public int drop(int col, Token token) {
        if (!canDrop(col)) return -1;
        for (int row = ROWS - 1; row >= 0; row--) {
            if (grid[row][col] == null) {
                grid[row][col] = token;
                tokenCount++;
                return row;
            }
        }
        return -1;
    }

    public void clear() {
        for (Token[] row : grid) {
            Arrays.fill(row, null);
        }
        tokenCount = 0;
    }

    public List<Position> findWinningLine() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col <= COLS - 4; col++) {
                Token t = grid[row][col];
                if (t != null && t == grid[row][col + 1] && t == grid[row][col + 2] && t == grid[row][col + 3]) {
                    return List.of(new Position(row, col), new Position(row, col + 1),
                                   new Position(row, col + 2), new Position(row, col + 3));
                }
            }
        }

        for (int row = 0; row <= ROWS - 4; row++) {
            for (int col = 0; col < COLS; col++) {
                Token t = grid[row][col];
                if (t != null && t == grid[row + 1][col] && t == grid[row + 2][col] && t == grid[row + 3][col]) {
                    return List.of(new Position(row, col), new Position(row + 1, col),
                                   new Position(row + 2, col), new Position(row + 3, col));
                }
            }
        }

        for (int row = 0; row <= ROWS - 4; row++) {
            for (int col = 0; col <= COLS - 4; col++) {
                Token t = grid[row][col];
                if (t != null && t == grid[row + 1][col + 1] && t == grid[row + 2][col + 2] && t == grid[row + 3][col + 3]) {
                    return List.of(new Position(row, col), new Position(row + 1, col + 1),
                                   new Position(row + 2, col + 2), new Position(row + 3, col + 3));
                }
            }
        }

        for (int row = 0; row <= ROWS - 4; row++) {
            for (int col = 3; col < COLS; col++) {
                Token t = grid[row][col];
                if (t != null && t == grid[row + 1][col - 1] && t == grid[row + 2][col - 2] && t == grid[row + 3][col - 3]) {
                    return List.of(new Position(row, col), new Position(row + 1, col - 1),
                                   new Position(row + 2, col - 2), new Position(row + 3, col - 3));
                }
            }
        }

        return List.of();
    }

    public boolean isFull() {
        return tokenCount == ROWS * COLS;
    }

    public Token getToken(int row, int col) {
        return inBounds(row, col) ? grid[row][col] : null;
    }

    public int getEmptySlots() {
        return ROWS * COLS - tokenCount;
    }

    private boolean inBounds(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }
}
