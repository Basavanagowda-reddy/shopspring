package com.shopspring.shopspring.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * REST GLOBAL EXCEPTION HANDLER — FOR REST API ENDPOINTS ONLY
 *
 * @RestControllerAdvice = applies only to @RestController classes.
 * Returns JSON responses instead of Thymeleaf HTML views.
 *
 * This is separate from GlobalExceptionHandler to avoid the
 * "Ambiguous @ExceptionHandler" startup error in Spring Boot 3.
 */
@RestControllerAdvice
public class RestGlobalExceptionHandler {

    // ── Handles 404: resource not found → returns JSON error body ─────

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFoundRest(
            ResourceNotFoundException ex) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                    "status",  "404",
                    "message", ex.getMessage()
                ));
    }

    // ── Handles @Valid failures → returns map of field → error msg ────

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        // Loop through each field error and collect field name + message
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errors); // 400 Bad Request
    }
}