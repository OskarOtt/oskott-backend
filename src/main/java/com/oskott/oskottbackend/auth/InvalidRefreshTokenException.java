package com.oskott.oskottbackend.auth;

public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException() {
        super("Refresh token is invalid, expired, or not a refresh token");
    }
}
