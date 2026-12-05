package com.gamemanager.games.connectfour;

public class MousePlayer extends BasePlayer {

    public MousePlayer(String name, Token token) {
        super(name, token);
    }

    @Override
    public Controls getControls() {
        return Controls.MOUSE;
    }

    @Override
    public String getDisplayName() {
        return getName() + " (Mouse)";
    }
}
