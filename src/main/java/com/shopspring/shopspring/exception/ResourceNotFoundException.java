package com.shopspring.shopspring.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * RESOURCE NOT FOUND EXCEPTION
 *
 * Thrown when a product, user, order, etc. cannot be found by ID.
 *
 * @ResponseStatus(HttpStatus.NOT_FOUND):
 *   Tells Spring to return HTTP 404 when this exception is thrown.
 *   Without this, Spring would return HTTP 500 by default.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    // RuntimeException = unchecked (no try-catch required by caller)

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " not found with id: " + id);
    }
}