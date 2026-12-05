package com.gamemanager.games.connectfour;

public abstract class BasePlayer implements ConnectFourPlayer {

    private final String name;
    private final Token token;

    protected BasePlayer(String name, Token token) {
        this.name = name;
        this.token = token;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Token getToken() {
        return token;
    }
}
