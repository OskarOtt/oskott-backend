package com.oskott.oskottbackend.pushup;

public class InvalidEntryAmountException extends RuntimeException {
    public InvalidEntryAmountException() {
        super("Pushup amount cannot be negative");
    }
}
