package com.gamemanager.games.blackjack;

import java.util.ArrayList;
import java.util.List;

public class Hand {

    private static final int BLACKJACK_VALUE = 21;
    private static final int ACE_BONUS_VALUE = 10; // The value to subtract when counting an Ace as 1 instead of 11

    private final List<Card> cards;

    public Hand() {
        this.cards = new ArrayList<>();
    }

    public void add(Card card) {
        this.cards.add(card);
    }

    public List<Card> getCards() {
        return List.copyOf(cards);
    }

    public void clear() {
        cards.clear();
    }

    public int getValue() {
        int total = hardTotal();
        if(hasAce() && total + ACE_BONUS_VALUE <= BLACKJACK_VALUE) {
            total+= ACE_BONUS_VALUE;
        }
        return total;
    }

    public boolean isSoft() {
        return hasAce() && hardTotal() + ACE_BONUS_VALUE <= BLACKJACK_VALUE;
    }

    public boolean isBust() {
        return getValue() > BLACKJACK_VALUE;
    }

     private int hardTotal() {
        int total = 0;
        for (Card card : cards) {
            total += card.getValue();
        }
        return total;
    }

    private boolean hasAce() {
        for (Card card : cards) {
            if (card.getRank().equals("A")) {
                return true;
            }
        }
        return false;
    }



}
