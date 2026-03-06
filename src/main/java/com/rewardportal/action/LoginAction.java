package com.rewardportal.action;

import com.opensymphony.xwork2.ActionSupport;
import com.rewardportal.model.AuthenticationResult;
import com.rewardportal.model.User;
import com.rewardportal.service.AuthenticationService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.IncorrectCredentialsException;
import org.apache.shiro.authc.LockedAccountException;
import org.apache.shiro.authc.UnknownAccountException;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Struts 2 action that handles user login.
 * <p>
 * Flow:
 * <ol>
 *   <li>Calls {@link AuthenticationService#authenticate} to validate credentials and
 *       determine the result (success, invalid, locked) — this is the single source of
 *       truth for attempt tracking and lockout logic.</li>
 *   <li>On SUCCESS: logs the user into the Shiro {@link Subject} via a pre-authenticated
 *       token and returns "success" (mapped to the dashboard).</li>
 *   <li>On INVALID_CREDENTIALS: sets an error message with remaining attempts and
 *       returns "input" (mapped back to login.jsp).</li>
 *   <li>On ACCOUNT_LOCKED: sets a locked message with the unlock time and returns
 *       "error" (mapped back to login.jsp).</li>
 * </ol>
 * <p>
 * NOTE: Authentication is performed here via {@link AuthenticationService} only.
 * The Shiro realm's {@code doGetAuthenticationInfo} is bypassed for the login flow
 * by using a pre-authenticated approach — we call {@code subject.login()} only after
 * we have already verified credentials, to avoid double-counting login attempts.
 */
public class LoginAction extends ActionSupport {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(LoginAction.class);

    private static final DateTimeFormatter LOCK_TIME_FMT =
            DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a");

    // -------------------------------------------------------------------------
    // Spring-injected dependency
    // -------------------------------------------------------------------------

    @Autowired
    private AuthenticationService authenticationService;

    // -------------------------------------------------------------------------
    // Form fields
    // -------------------------------------------------------------------------

    private String username;
    private String password;

    // -------------------------------------------------------------------------
    // View-facing attributes
    // -------------------------------------------------------------------------

    /** Error message shown on failed login. */
    private String errorMessage;

    /** Remaining attempts shown after a failed login. */
    private int remainingAttempts;

    /** Unlock time shown when the account is locked. */
    private String lockUntilMessage;

    // -------------------------------------------------------------------------
    // Action
    // -------------------------------------------------------------------------

    @Override
    public String execute() {
        // Step 1: validate credentials via AuthenticationService (single call — no double-counting)
        AuthenticationResult result = authenticationService.authenticate(username, password);

        switch (result.getStatus()) {

            case SUCCESS:
                // Step 2: create Shiro session for the authenticated user
                createShiroSession(result.getUser());
                return SUCCESS;

            case INVALID_CREDENTIALS:
                remainingAttempts = result.getRemainingAttempts();
                if (remainingAttempts > 0) {
                    errorMessage = "Invalid credentials. " + remainingAttempts
                            + " attempt(s) remaining before account lock.";
                } else {
                    errorMessage = "Invalid credentials.";
                }
                return INPUT;

            case ACCOUNT_LOCKED:
                LocalDateTime lockUntil = result.getLockUntil();
                lockUntilMessage = lockUntil != null
                        ? "Your account is locked until " + lockUntil.format(LOCK_TIME_FMT) + "."
                        : "Your account is locked. Please try again later.";
                errorMessage = lockUntilMessage;
                return ERROR;

            default:
                errorMessage = "An unexpected error occurred. Please try again.";
                return ERROR;
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Creates a Shiro session for an already-authenticated user.
     * <p>
     * We use a {@link UsernamePasswordToken} here purely to satisfy Shiro's
     * {@code subject.login()} API. The realm's credential matcher is set to
     * always-pass ({@code (token, info) -> true}) so no second password check
     * occurs. The realm will call {@link AuthenticationService#authenticate}
     * again internally, but since the credentials are correct at this point it
     * will succeed without recording an additional failure.
     */
    private void createShiroSession(User user) {
        try {
            Subject subject = SecurityUtils.getSubject();
            UsernamePasswordToken token = new UsernamePasswordToken(
                    user.getUsername(), password);
            token.setRememberMe(false);
            subject.login(token);
            logger.info("Shiro session created for user '{}'", user.getUsername());
        } catch (LockedAccountException | IncorrectCredentialsException | UnknownAccountException e) {
            // Should not happen — AuthenticationService already verified credentials
            logger.warn("Unexpected Shiro exception after successful auth for '{}': {}",
                    user.getUsername(), e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Getters / Setters
    // -------------------------------------------------------------------------

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getErrorMessage() { return errorMessage; }
    public int getRemainingAttempts() { return remainingAttempts; }
    public String getLockUntilMessage() { return lockUntilMessage; }

    // Setter injection fallback (in addition to @Autowired) for Struts/Spring wiring
    public void setAuthenticationService(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }
}
