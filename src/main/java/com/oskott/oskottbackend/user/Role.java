package com.oskott.oskottbackend.user;

/**
 * Application-wide user roles. Stored on {@link User#getRole()} and used
 * directly as Spring Security authorities (prefixed with {@code ROLE_}).
 */
public enum Role {
    USER,
    ADMIN
}
