package org.example.scrumproject.exception;

/** Base class of every "resource not found" error; mapped to HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
