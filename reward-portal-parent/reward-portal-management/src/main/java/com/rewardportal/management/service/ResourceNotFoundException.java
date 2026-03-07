package com.rewardportal.management.service;

/**
 * Exception thrown when a requested resource is not found.
 * Used for catalog items, categories, and other resources that may not exist.
 */
public class ResourceNotFoundException extends RuntimeException {
    
    /**
     * Constructs a new ResourceNotFoundException with the specified detail message.
     * 
     * @param message the detail message
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
