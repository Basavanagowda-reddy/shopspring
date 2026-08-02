package com.shopspring.shopspring.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * GLOBAL EXCEPTION HANDLER — THYMELEAF MVC VIEWS ONLY
 * BUG FIXED: Added @ResponseStatus so Spring sets correct HTTP status codes.
 * REQUIRES: templates/error/404.html and templates/error/500.html
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND) // FIXED: was missing
    public String handleNotFound(ResourceNotFoundException ex, Model model) {
        model.addAttribute("errorCode",    "404");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error/404";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) // FIXED: was missing
    public String handleGeneral(Exception ex, Model model) {
        model.addAttribute("errorCode",    "500");
        model.addAttribute("errorMessage", "An unexpected error occurred. Please try again.");
        return "error/500";
    }
}