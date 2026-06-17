package com.learning.crudapi.common.exception;

/**
 * Thrown when a request is syntactically valid but breaks a domain rule
 * (e.g. ordering more units than are in stock). Mapped to HTTP 422.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
