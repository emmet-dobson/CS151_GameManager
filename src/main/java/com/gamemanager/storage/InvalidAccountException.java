package com.gamemanager.storage;

// Thrown when an account cannot be created.
public class InvalidAccountException extends Exception {
    public InvalidAccountException(String message) {
        super(message);
    }
}
