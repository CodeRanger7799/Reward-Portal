package com.rewardportal.management.service;

/**
 * Exception thrown when a user attempts to redeem an item but does not have sufficient reward points.
 */
public class InsufficientPointsException extends RuntimeException {
    
    public InsufficientPointsException(String message) {
        super(message);
    }
}
