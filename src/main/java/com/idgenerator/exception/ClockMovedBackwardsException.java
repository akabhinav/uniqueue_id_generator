package com.idgenerator.exception;

/**
 * Exception thrown when the system clock moves backwards.
 * This can cause ID collisions and must be handled appropriately.
 */
public class ClockMovedBackwardsException extends RuntimeException {

    public ClockMovedBackwardsException(String message) {
        super(message);
    }

    public ClockMovedBackwardsException(String message, Throwable cause) {
        super(message, cause);
    }
}
