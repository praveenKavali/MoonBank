package com.MoonBank.Moon.exceptionHandler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles {@link RuntimeException} thrown within the application.
     * <p>
     * This method is invoked automatically by Spring when a RuntimeException
     * occurs in any controller. It returns a {@link ResponseEntity} with
     * HTTP 400 (Bad Request) status and the exception message in the response body.
     *
     * @param ex the RuntimeException that was thrown
     * @return ResponseEntity containing the error message and HTTP 400 status
     */

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    /**
     * Handles {@link UsernameNotFoundException} thrown within the application
     * <p>
     * It will be automatically invoked by Spring when a UsernameNotFound occurs in any controller.
     * It returns {@link ResponseEntity} with HTTP 404 (Un authorised) status and exception message in the response body.
     *
     * @param ex the UsernameNotFound exception that was thrown
     * @return ResponseEntity containing the error message and HTTp 404 status.*/
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<String> handleUsernameNotFoundException(UsernameNotFoundException ex) {
        return ResponseEntity.status(404).body(ex.getMessage());
    }

    /**
     * Handles {@link ResponseStatusException} thrown within the application
     * <p>
     * It will be automatically invoked by Spring when a UsernameNotFound occurs in any controller.
     * It returns {@link ResponseEntity} with HTTP 404 (Un authorised) status and exception message in the response body.
     *
     * @param ex ResponseStatus exception that was thrown
     * @return ResponseEntity containing the error message and HTTp 404 status.*/
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleResponseStatusException(ResponseStatusException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ex.getMessage());
    }

}
