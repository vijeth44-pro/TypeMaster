package com.typemaster.exception;

/**
 * Thrown when a JDBC or MySQL database operation fails.
 */
public class DatabaseException extends TypeMasterException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
