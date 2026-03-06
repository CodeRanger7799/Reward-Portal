package com.rewardportal.model;

/**
 * Encapsulates the outcome of an authentication attempt.
 */
public class AuthenticationResult {

    public enum Status {
        SUCCESS,
        INVALID_CREDENTIALS,
        ACCOUNT_LOCKED
    }

    private final Status status;
    private final User user;
    private final int remainingAttempts;
    private final java.time.LocalDateTime lockUntil;

    private AuthenticationResult(Status status, User user, int remainingAttempts,
                                  java.time.LocalDateTime lockUntil) {
        this.status = status;
        this.user = user;
        this.remainingAttempts = remainingAttempts;
        this.lockUntil = lockUntil;
    }

    public static AuthenticationResult success(User user) {
        return new AuthenticationResult(Status.SUCCESS, user, 0, null);
    }

    public static AuthenticationResult invalidCredentials(int remainingAttempts) {
        return new AuthenticationResult(Status.INVALID_CREDENTIALS, null, remainingAttempts, null);
    }

    public static AuthenticationResult accountLocked(java.time.LocalDateTime lockUntil) {
        return new AuthenticationResult(Status.ACCOUNT_LOCKED, null, 0, lockUntil);
    }

    public boolean isSuccess() { return status == Status.SUCCESS; }
    public Status getStatus() { return status; }
    public User getUser() { return user; }
    public int getRemainingAttempts() { return remainingAttempts; }
    public java.time.LocalDateTime getLockUntil() { return lockUntil; }
}
