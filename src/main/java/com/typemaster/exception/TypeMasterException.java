package com.typemaster.exception;

/**
 * Base exception for all domain and infrastructure errors in TypeMaster.
 */
public class TypeMasterException extends Exception {

    public TypeMasterException(String message) {
        super(message);
    }

    public TypeMasterException(String message, Throwable cause) {
        super(message, cause);
    }
}
