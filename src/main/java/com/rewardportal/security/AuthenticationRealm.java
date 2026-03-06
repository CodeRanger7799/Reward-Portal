package com.rewardportal.security;

import com.rewardportal.dao.UserDAO;
import com.rewardportal.model.User;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Custom Shiro Realm that establishes a security principal for an already-authenticated user.
 * <p>
 * Authentication (credential verification, attempt tracking, lockout) is handled entirely
 * by {@link com.rewardportal.service.AuthenticationService} inside {@link com.rewardportal.action.LoginAction}.
 * By the time {@code subject.login()} is called, the credentials have already been verified.
 * <p>
 * This realm's sole responsibility is to:
 * <ol>
 *   <li>Look up the {@link User} entity by username to use as the Shiro principal.</li>
 *   <li>Provide authorization info (roles/permissions) for the principal.</li>
 * </ol>
 * The credential matcher is set to always-pass so Shiro does not perform a second
 * password check, and no additional login attempt is recorded here.
 */
public class AuthenticationRealm extends AuthorizingRealm {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationRealm.class);

    @Autowired
    private UserDAO userDAO;

    public AuthenticationRealm() {
        // Disable Shiro's built-in credential matching — credentials are verified
        // by AuthenticationService before subject.login() is ever called.
        setCredentialsMatcher((token, info) -> true);
    }

    // -------------------------------------------------------------------------
    // Authentication
    // -------------------------------------------------------------------------

    /**
     * Returns authentication info for the given token.
     * <p>
     * This method is only called after {@link com.rewardportal.action.LoginAction}
     * has already verified the credentials via {@link com.rewardportal.service.AuthenticationService}.
     * We simply look up the user to populate the Shiro principal — no password
     * re-verification or attempt recording occurs here.
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token)
            throws AuthenticationException {

        UsernamePasswordToken upToken = (UsernamePasswordToken) token;
        String username = upToken.getUsername();

        if (username == null || username.isEmpty()) {
            throw new UnknownAccountException("Username must not be empty");
        }

        User user = userDAO.findByUsername(username);
        if (user == null) {
            throw new UnknownAccountException("No account found for username: " + username);
        }

        if (Boolean.TRUE.equals(user.getAccountLocked())) {
            throw new LockedAccountException("Account is locked: " + username);
        }

        logger.debug("Shiro realm: principal established for '{}'", username);
        // Store the User object as the principal; credential matcher always passes
        return new SimpleAuthenticationInfo(user, upToken.getCredentials(), getName());
    }

    // -------------------------------------------------------------------------
    // Authorization
    // -------------------------------------------------------------------------

    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        SimpleAuthorizationInfo info = new SimpleAuthorizationInfo();
        Object principal = principals.getPrimaryPrincipal();
        if (principal instanceof User) {
            User user = (User) principal;
            // Assign "admin" role for users whose username starts with "admin"
            // Replace with a proper role lookup once a roles table exists
            if (user.getUsername() != null && user.getUsername().startsWith("admin")) {
                info.addRole("admin");
            }
            info.addRole("user");
        }
        return info;
    }
}
