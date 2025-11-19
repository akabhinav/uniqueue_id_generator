package com.idgenerator.exception;

/**
 * Exception thrown when the system clock is invalid or unreliable.
 */
public class InvalidSystemClockException extends RuntimeException {

    public InvalidSystemClockException(String message) {
        super(message);
    }

    public InvalidSystemClockException(String message, Throwable cause) {
        super(message, cause);
    }
}
