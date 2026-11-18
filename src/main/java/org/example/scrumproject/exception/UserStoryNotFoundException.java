package org.example.scrumproject.exception;

public class UserStoryNotFoundException extends ResourceNotFoundException {
    public UserStoryNotFoundException(String message) {
        super(message);
    }
}
