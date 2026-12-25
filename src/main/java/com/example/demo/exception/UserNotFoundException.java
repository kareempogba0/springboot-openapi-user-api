package com.example.demo.exception;

public class UserNotFoundException extends RuntimeException {
    private final Long userId;

    public UserNotFoundException(Long id) {
        super("User with id: " + id + " not found");
        this.userId = id;
    }

    public Long getUserId() {
        return userId;
    }
}
