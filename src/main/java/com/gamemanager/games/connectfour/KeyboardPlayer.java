package com.gamemanager.games.connectfour;

public class KeyboardPlayer extends BasePlayer {

    public KeyboardPlayer(String name, Token token) {
        super(name, token);
    }

    @Override
    public Controls getControls() {
        return Controls.KEYBOARD;
    }

    @Override
    public String getDisplayName() {
        return getName() + " (Keyboard)";
    }
}
