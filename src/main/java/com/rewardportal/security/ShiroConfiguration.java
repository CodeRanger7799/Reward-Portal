package com.rewardportal.security;

import org.apache.shiro.cache.MemoryConstrainedCacheManager;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.session.mgt.DefaultSessionManager;
import org.apache.shiro.spring.LifecycleBeanPostProcessor;
import org.apache.shiro.spring.security.interceptor.AuthorizationAttributeSourceAdvisor;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.apache.shiro.web.session.mgt.DefaultWebSessionManager;
import org.springframework.aop.framework.autoproxy.DefaultAdvisorAutoProxyCreator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

/**
 * Spring {@link Configuration} class that wires Apache Shiro into the application.
 * <p>
 * Key settings:
 * <ul>
 *   <li>Custom {@link AuthenticationRealm} delegates to {@link com.rewardportal.service.AuthenticationService}</li>
 *   <li>Session timeout: 30 minutes of inactivity (1 800 000 ms)</li>
 *   <li>Single active session per user via {@link KickoutSessionControlFilter}</li>
 *   <li>In-memory cache manager (replace with EhCache/Redis for clustered deployments)</li>
 * </ul>
 */
@Configuration
public class ShiroConfiguration {

    /** 30 minutes in milliseconds. */
    private static final long SESSION_TIMEOUT_MS = 30 * 60 * 1000L;

    // -------------------------------------------------------------------------
    // Realm
    // -------------------------------------------------------------------------

    /**
     * Custom realm that delegates authentication to {@link com.rewardportal.service.AuthenticationService}.
     * The {@code @Autowired} field inside the realm is satisfied by Spring after
     * the bean is created.
     */
    @Bean
    public AuthenticationRealm authenticationRealm() {
        return new AuthenticationRealm();
    }

    // -------------------------------------------------------------------------
    // Cache Manager
    // -------------------------------------------------------------------------

    /**
     * In-memory cache manager used for session kick-out tracking and realm caching.
     * For production clusters, swap this for an EhCache or Redis-backed manager.
     */
    @Bean
    public MemoryConstrainedCacheManager shiroCacheManager() {
        return new MemoryConstrainedCacheManager();
    }

    // -------------------------------------------------------------------------
    // Session Manager
    // -------------------------------------------------------------------------

    /**
     * Web-aware session manager with a 30-minute inactivity timeout.
     * Sessions are stored server-side; the session ID is transmitted via cookie.
     */
    @Bean
    public DefaultWebSessionManager sessionManager() {
        DefaultWebSessionManager manager = new DefaultWebSessionManager();
        manager.setGlobalSessionTimeout(SESSION_TIMEOUT_MS);
        manager.setDeleteInvalidSessions(true);
        manager.setSessionValidationSchedulerEnabled(true);
        // Use Shiro's own session cookie (not the container's JSESSIONID)
        manager.setSessionIdCookieEnabled(true);
        return manager;
    }

    // -------------------------------------------------------------------------
    // Security Manager
    // -------------------------------------------------------------------------

    /**
     * Central Shiro {@link SecurityManager} wiring realm, session manager, and cache.
     */
    @Bean
    public DefaultWebSecurityManager securityManager() {
        DefaultWebSecurityManager manager = new DefaultWebSecurityManager();
        manager.setRealm(authenticationRealm());
        manager.setSessionManager(sessionManager());
        manager.setCacheManager(shiroCacheManager());
        return manager;
    }

    // -------------------------------------------------------------------------
    // Kickout filter
    // -------------------------------------------------------------------------

    /**
     * Filter that enforces a single active session per user.
     * When a user logs in from a second browser/device the previous session is
     * invalidated and the user is redirected to the login page.
     */
    @Bean
    public KickoutSessionControlFilter kickoutSessionControlFilter() {
        KickoutSessionControlFilter filter = new KickoutSessionControlFilter();
        filter.setSessionManager(sessionManager());
        filter.setCacheManager(shiroCacheManager());
        filter.setKickoutUrl("/login?kickout=1");
        return filter;
    }

    // -------------------------------------------------------------------------
    // Shiro lifecycle & AOP support
    // -------------------------------------------------------------------------

    /**
     * Ensures Shiro beans that implement {@code Initializable} / {@code Destroyable}
     * have their lifecycle methods called by Spring.
     */
    @Bean
    public LifecycleBeanPostProcessor lifecycleBeanPostProcessor() {
        return new LifecycleBeanPostProcessor();
    }

    /**
     * Enables Spring AOP proxying so that {@code @RequiresRoles} /
     * {@code @RequiresPermissions} annotations work on Spring beans.
     * Must depend on {@code lifecycleBeanPostProcessor} to ensure correct ordering.
     */
    @Bean
    @DependsOn("lifecycleBeanPostProcessor")
    public DefaultAdvisorAutoProxyCreator defaultAdvisorAutoProxyCreator() {
        DefaultAdvisorAutoProxyCreator creator = new DefaultAdvisorAutoProxyCreator();
        creator.setProxyTargetClass(true);
        return creator;
    }

    /**
     * Advisor that intercepts method calls and enforces Shiro authorization
     * annotations ({@code @RequiresRoles}, {@code @RequiresPermissions}, etc.).
     */
    @Bean
    public AuthorizationAttributeSourceAdvisor authorizationAttributeSourceAdvisor() {
        AuthorizationAttributeSourceAdvisor advisor = new AuthorizationAttributeSourceAdvisor();
        advisor.setSecurityManager(securityManager());
        return advisor;
    }
}
