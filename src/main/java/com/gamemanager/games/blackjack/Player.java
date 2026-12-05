package com.gamemanager.games.blackjack;

public class Player {
    private String name;
    private int balance;
    private int bet;
    private final Hand hand = new Hand();

    public Player(String name, int startingBalance) {
        this.name = name;
        this.balance = startingBalance;
    }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public int getBalance() { return balance; }

    public void setBalance(int balance) { this.balance = balance; }

    public void adjustBalance(int amount) { this.balance += amount; }

    public int getBet() { return bet; }

    public void setBet(int bet) {
        if (bet > balance) {
            throw new IllegalArgumentException("Bet cannot exceed current balance");
        }
        this.bet = bet;
    }

    public Hand getHand() { return hand; }

    public void addCard(Card card) { hand.add(card); }

    public int getHandValue() { return hand.getValue(); }

    public void clearHand() {
        hand.clear();
        bet = 0;
    }
}