/**
 * Exception classes and global exception handler for the REST API.
 * 
 * This package contains:
 * - Custom exception classes for business logic errors
 * - GlobalExceptionHandler with @RestControllerAdvice for centralized error handling
 * 
 * Exceptions:
 * - ResourceNotFoundException: Thrown when a requested resource is not found (404)
 * - InsufficientPointsException: Thrown when user lacks points for redemption (400)
 * - AccountLockedException: Thrown when account is locked due to failed login attempts (403)
 * 
 * The GlobalExceptionHandler converts exceptions to standardized JSON error responses
 * with appropriate HTTP status codes.
 */
package com.rewardportal.facade.exception;
