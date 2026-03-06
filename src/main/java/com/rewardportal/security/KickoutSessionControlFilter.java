package com.rewardportal.security;

import org.apache.shiro.cache.Cache;
import org.apache.shiro.cache.CacheManager;
import org.apache.shiro.session.Session;
import org.apache.shiro.session.mgt.DefaultSessionKey;
import org.apache.shiro.session.mgt.SessionManager;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.web.filter.AccessControlFilter;
import org.apache.shiro.web.util.WebUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.Serializable;

/**
 * Shiro filter that enforces a single active session per user.
 * <p>
 * When a user logs in from a second location the <em>previous</em> session is
 * marked for kick-out. On the next request that old session is invalidated and
 * the user is redirected to the login page with a message explaining why.
 * <p>
 * The filter stores a mapping of {@code username → sessionId} in a Shiro cache
 * named {@value #CACHE_NAME}. The cache must be configured in the
 * {@code CacheManager} wired into the {@code SecurityManager}.
 */
public class KickoutSessionControlFilter extends AccessControlFilter {

    private static final Logger logger = LoggerFactory.getLogger(KickoutSessionControlFilter.class);

    /** Name of the session attribute set when a session should be kicked out. */
    static final String KICKOUT_ATTR = "kickout";

    /** Name of the Shiro cache used to track username → sessionId. */
    static final String CACHE_NAME = "shiro-kickout-session";

    private SessionManager sessionManager;
    private CacheManager cacheManager;
    private String kickoutUrl = "/login?kickout=1";

    // -------------------------------------------------------------------------
    // Setters (wired by Spring / ShiroConfiguration)
    // -------------------------------------------------------------------------

    public void setSessionManager(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    public void setCacheManager(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    public void setKickoutUrl(String kickoutUrl) {
        this.kickoutUrl = kickoutUrl;
    }

    // -------------------------------------------------------------------------
    // Filter logic
    // -------------------------------------------------------------------------

    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response,
                                      Object mappedValue) throws Exception {
        Subject subject = getSubject(request, response);
        if (!subject.isAuthenticated() && !subject.isRemembered()) {
            // Not logged in — let other filters handle it
            return true;
        }

        Session session = subject.getSession();
        String username = subject.getPrincipal() instanceof String
                ? (String) subject.getPrincipal()
                : getPrincipalUsername(subject);

        if (username == null) {
            return true;
        }

        Serializable sessionId = session.getId();
        Cache<String, Serializable> cache = getCache();

        Serializable cachedSessionId = cache.get(username);

        if (cachedSessionId == null) {
            // No existing session — register current session
            cache.put(username, sessionId);
        } else if (!cachedSessionId.equals(sessionId)) {
            // A different session is cached. Two cases:
            // 1. This IS the new session (just logged in) — update cache, mark old session for kickout
            // 2. This IS the old session — it should be kicked out
            //
            // We distinguish by checking if this session has the kickout attribute already set.
            // If not, treat this as the NEW session: update cache and kick out the old one.
            if (!Boolean.TRUE.equals(session.getAttribute(KICKOUT_ATTR))) {
                // This is the new session — update cache to point to it
                // and mark the old session for kickout
                cache.put(username, sessionId);
                try {
                    Session oldSession = sessionManager.getSession(new DefaultSessionKey(cachedSessionId));
                    if (oldSession != null) {
                        oldSession.setAttribute(KICKOUT_ATTR, Boolean.TRUE);
                    }
                } catch (Exception e) {
                    logger.debug("Old session {} already expired: {}", cachedSessionId, e.getMessage());
                }
            }
        }

        // If this session has been marked for kick-out, invalidate it now
        if (Boolean.TRUE.equals(session.getAttribute(KICKOUT_ATTR))) {
            logger.info("Kicking out session {} for user '{}'", sessionId, username);
            try {
                subject.logout();
            } catch (Exception e) {
                logger.debug("Exception during kickout logout (expected): {}", e.getMessage());
            }
            return false;
        }

        return true;
    }

    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response)
            throws Exception {
        WebUtils.issueRedirect(request, response, kickoutUrl);
        return false;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Cache<String, Serializable> getCache() {
        return cacheManager.getCache(CACHE_NAME);
    }

    private String getPrincipalUsername(Subject subject) {
        Object principal = subject.getPrincipal();
        if (principal == null) {
            return null;
        }
        if (principal instanceof com.rewardportal.model.User) {
            return ((com.rewardportal.model.User) principal).getUsername();
        }
        return principal.toString();
    }
}
