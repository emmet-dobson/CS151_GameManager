package com.gamemanager.games.blackjack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Deck {

    private final Random random = new Random();
    private final List<Card> cards = new ArrayList<>();
    private int nextIndex;

    public Deck() {
        reset();
    }

    /** Rebuilds all 52 cards and shuffles them. */
    public void reset() {
        cards.clear();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
        Collections.shuffle(cards, random);
        nextIndex = 0;
    }

    /** Returns the next card. Reshuffles if the deck runs out. */
    public Card draw() {
        if (nextIndex >= cards.size()) {
            reset();
        }
        return cards.get(nextIndex++);
    }
}