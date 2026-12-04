package com.typemaster.exception;

/**
 * Thrown when user registration or login authentication fails.
 */
public class AuthenticationException extends TypeMasterException {

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
