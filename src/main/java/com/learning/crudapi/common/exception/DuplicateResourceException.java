package com.learning.crudapi.common.exception;

/**
 * Thrown when creating a resource that violates a uniqueness rule (e.g. an email
 * that already exists). Mapped to HTTP 409 Conflict.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
