package org.example.scrumproject.exception;

public class ProductBacklogNotFoundException extends RuntimeException {
    public ProductBacklogNotFoundException(String message) {
        super(message);
    }
}
