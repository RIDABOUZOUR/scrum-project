package org.example.scrumproject.exception;

public class EpicNotFoundException extends ResourceNotFoundException {
    public EpicNotFoundException(String message) {
        super(message);
    }
}
