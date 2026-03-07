package com.rewardportal.facade.exception;

/**
 * Exception thrown when a user attempts to redeem an item but has insufficient reward points.
 * Results in HTTP 400 Bad Request response.
 */
public class InsufficientPointsException extends RuntimeException {
    
    public InsufficientPointsException(String message) {
        super(message);
    }
    
    public InsufficientPointsException(String message, Throwable cause) {
        super(message, cause);
    }
}
