package org.example.scrumproject.exception;

public class ProductBacklogNotFoundException extends ResourceNotFoundException {
    public ProductBacklogNotFoundException(String message) {
        super(message);
    }
}
