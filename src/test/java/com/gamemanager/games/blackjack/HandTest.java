package com.gamemanager.games.blackjack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HandTest {

    private Hand handOf(Rank... ranks) {
        Hand hand = new Hand();
        for (Rank r : ranks) hand.add(new Card(r, Suit.SPADES));
        return hand;
    }

    @Test
    void aceCountsAsElevenWhenItFits() {
        Hand hand = handOf(Rank.ACE, Rank.SIX);
        assertEquals(17, hand.getValue());
        assertTrue(hand.isSoft());
    }

    @Test
    void aceCountsAsOneWhenElevenWouldBust() {
        Hand hand = handOf(Rank.ACE, Rank.SIX, Rank.TEN);
        assertEquals(17, hand.getValue());
        assertFalse(hand.isSoft());
    }

    @Test
    void twoAcesAndNineIsTwentyOne() {
        assertEquals(21, handOf(Rank.ACE, Rank.ACE, Rank.NINE).getValue());
    }

    @Test
    void bustOnlyWhenOverTwentyOneWithAcesAsOne() {
        assertTrue(handOf(Rank.TEN, Rank.TEN, Rank.FIVE).isBust());
        assertFalse(handOf(Rank.ACE, Rank.TEN, Rank.TEN).isBust());
    }
}