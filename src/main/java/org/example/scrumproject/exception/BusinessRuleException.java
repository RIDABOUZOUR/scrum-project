package org.example.scrumproject.exception;

/** A request that is well-formed but violates a domain rule (e.g. invalid sprint transition); mapped to HTTP 409. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
