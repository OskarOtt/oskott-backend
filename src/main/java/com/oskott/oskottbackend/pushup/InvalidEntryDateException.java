package com.oskott.oskottbackend.pushup;

public class InvalidEntryDateException extends RuntimeException {
    public InvalidEntryDateException() {
        super("Cannot log pushups for a future date");
    }
}
