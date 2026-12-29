package com.oskott.oskottbackend.pushup;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String username) {
        super("No such user: " + username);
    }
}
