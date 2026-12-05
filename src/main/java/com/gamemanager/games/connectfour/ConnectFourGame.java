package com.gamemanager.games.connectfour;

import java.util.List;

import com.gamemanager.games.AbstractGame;
import com.gamemanager.games.connectfour.ConnectFourPlayer.Controls;

public class ConnectFourGame extends AbstractGame {

    private static final int WIN_BASE_SCORE = 100;
    private static final int POINTS_PER_EMPTY_SLOT = 10;
    private static final int DRAW_SCORE = 50;

    private final Board board = new Board();
    private final List<ConnectFourPlayer> players = List.of(
        new MousePlayer("Player 1", Token.RED),
        new KeyboardPlayer("Player 2", Token.YELLOW)
    );

    private int turnIndex;
    private ConnectFourPlayer winner;
    private boolean draw;
    private List<Board.Position> winningLine = List.of();
    private Board.Position lastMove;

    public ConnectFourGame() {
        super("Connect Four");
        reset();
    }

    public boolean dropToken(int col) {
        if (isOver() || !board.canDrop(col)) return false;
        int row = board.drop(col, currentPlayer().getToken());
        lastMove = new Board.Position(row, col);
        checkGameOver();
        if (!isOver()) nextTurn();
        return true;
    }

    public boolean dropToken(int col, Controls input) {
        if (!isTurnOf(input)) return false;
        return dropToken(col);
    }

    public boolean isTurnOf(Controls input) {
        return !isOver() && currentPlayer().getControls() == input;
    }

    public boolean canDrop(int col) {
        return !isOver() && board.canDrop(col);
    }

    private void nextTurn() {
        turnIndex = (turnIndex + 1) % players.size();
    }

    private void checkGameOver() {
        winningLine = board.findWinningLine();
        if (!winningLine.isEmpty()) {
            winner = currentPlayer();
            setScore(WIN_BASE_SCORE + POINTS_PER_EMPTY_SLOT * board.getEmptySlots());
        } else if (board.isFull()) {
            draw = true;
            setScore(DRAW_SCORE);
        }
    }

    private ConnectFourPlayer currentPlayer() {
        return players.get(turnIndex);
    }

    public ConnectFourPlayer getCurrentPlayer() {
        return currentPlayer();
    }

    public List<ConnectFourPlayer> getPlayers() {
        return players;
    }

    public Token getTokenAt(int row, int col) {
        return board.getToken(row, col);
    }

    public Board.Position getLastMove() {
        return lastMove;
    }

    public ConnectFourPlayer getWinner() {
        return winner;
    }

    public boolean isDraw() {
        return draw;
    }

    public List<Board.Position> getWinningLine() {
        return List.copyOf(winningLine);
    }

    @Override
    public boolean isOver() {
        return winner != null || draw;
    }

    @Override
    public void reset() {
        board.clear();
        turnIndex = 0;
        winner = null;
        draw = false;
        winningLine = List.of();
        lastMove = null;
        setScore(0);
    }
}
