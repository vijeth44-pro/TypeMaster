package com.typemaster.exception;

/**
 * Thrown when user-supplied input violates validation rules.
 */
public class ValidationException extends TypeMasterException {

    public ValidationException(String message) {
        super(message);
    }
}
