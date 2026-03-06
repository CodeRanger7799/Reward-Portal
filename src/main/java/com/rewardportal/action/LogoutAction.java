package com.rewardportal.action;

import com.opensymphony.xwork2.ActionSupport;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Struts 2 action that handles user logout.
 * <p>
 * Retrieves the current Shiro {@link Subject}, calls {@code logout()} to
 * invalidate the session and clear the security context, then returns "success"
 * (mapped to a redirect to the login action).
 */
public class LogoutAction extends ActionSupport {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(LogoutAction.class);

    @Override
    public String execute() {
        Subject subject = SecurityUtils.getSubject();
        if (subject != null && subject.isAuthenticated()) {
            Object principal = subject.getPrincipal();
            subject.logout();   // invalidates Shiro session and clears security context
            logger.info("User '{}' logged out successfully", principal);
        }
        return SUCCESS;
    }
}
