package com.typemaster.exception;

/**
 * Thrown when no typing passage can be located for the requested criteria.
 */
public class PassageNotFoundException extends TypeMasterException {

    public PassageNotFoundException(String message) {
        super(message);
    }
}
