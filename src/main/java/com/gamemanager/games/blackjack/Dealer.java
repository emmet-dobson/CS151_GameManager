package com.gamemanager.games.blackjack;

public class Dealer extends Player {

    public Dealer() {
        super("Dealer", -1); // Dealer has no balance
    }

    public Card getUpCard() {
        if (getHand().getCards().isEmpty()) {
            return null; // No cards dealt yet
        }
        return getHand().getCards().get(0); // The first card is the "up" card
    }

    public boolean wantsHit() {
        return getHandValue() < 17; // Dealer hits on soft 17
    }
    
}
