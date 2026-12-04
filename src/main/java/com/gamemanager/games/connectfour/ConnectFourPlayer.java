package com.gamemanager.games.connectfour;

public interface ConnectFourPlayer {

    enum Controls {
        MOUSE, KEYBOARD
    }

    String getName();

    Token getToken();

    Controls getControls();

    String getDisplayName();
}
