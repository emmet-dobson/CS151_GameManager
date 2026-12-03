package com.gamemanager.games.blackjack;

import java.util.ArrayList;
import java.util.List;

public class Hand {

    private static final int BLACKJACK_LIMIT = 21;
    private static final int ACE_BONUS = 10;   // counting an ace as 11 instead of 1 adds 10

    private final List<Card> cards = new ArrayList<>();

    public void add(Card card) {
        cards.add(card);
    }

    public void clear() {
        cards.clear();
    }

    /** Read-only view, so the scene can display cards without changing them. */
    public List<Card> getCards() {
        return List.copyOf(cards);
    }

    /** Best total not over 21 if possible, otherwise the lowest total (aces count as 1). */
    public int getValue() {
        int total = hardTotal();
        if (hasAce() && total + ACE_BONUS <= BLACKJACK_LIMIT) {
            total += ACE_BONUS;
        }
        return total;
    }

    /** True when an ace is currently counted as 11. Dealer uses this for the soft-17 rule. */
    public boolean isSoft() {
        return hasAce() && hardTotal() + ACE_BONUS <= BLACKJACK_LIMIT;
    }

    public boolean isBust() {
        return hardTotal() > BLACKJACK_LIMIT;
    }

    /** Total with every ace counted as 1. */
    private int hardTotal() {
        int total = 0;
        for (Card card : cards) {
            total += card.getBaseValue();
        }
        return total;
    }

    private boolean hasAce() {
        for (Card card : cards) {
            if (card.isAce()) return true;
        }
        return false;
    }
}