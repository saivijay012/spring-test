package com.vijay.demo.exception;
import org.springframework.http.ResponseEntity;

public class GlobalExceptionHandler {
    public void handleResourceNotFoundException(RuntimeException ex) {

    }

    public void handleGlobalException(Exception ex) {

    }
}