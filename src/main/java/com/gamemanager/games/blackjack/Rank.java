package com.gamemanager.games.blackjack;

public enum Rank {
    ACE(1), TWO(2), THREE(3), FOUR(4), FIVE(5), SIX(6), SEVEN(7),
    EIGHT(8), NINE(9), TEN(10), JACK(10), QUEEN(10), KING(10);

    private final int baseValue;

    Rank(int baseValue) {
        this.baseValue = baseValue;
    }

    /** Value with aces counted as 1. Hand decides when an ace is worth 11. */
    public int getBaseValue() {
        return baseValue;
    }
}