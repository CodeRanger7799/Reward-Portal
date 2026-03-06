package com.rewardportal.action;

import com.opensymphony.xwork2.ActionSupport;
import com.rewardportal.model.Category;
import com.rewardportal.model.Redemption;
import com.rewardportal.model.User;
import com.rewardportal.service.CatalogService;
import com.rewardportal.service.RedemptionService;
import com.rewardportal.service.UserService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * Struts 2 action for the authenticated user's dashboard.
 * <p>
 * Enforces session check via Apache Shiro — unauthenticated requests are
 * redirected to the login page (result "login"). On success, exposes:
 * <ul>
 *   <li>{@code user} — the authenticated {@link User} object</li>
 *   <li>{@code rewardPointsBalance} — fresh balance fetched from the DB</li>
 *   <li>{@code lastUpdated} — formatted {@code lastLoginAt} timestamp</li>
 * </ul>
 */
public class DashboardAction extends ActionSupport {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(DashboardAction.class);

    private static final DateTimeFormatter DISPLAY_FMT =
            DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

    // -------------------------------------------------------------------------
    // Spring-injected dependencies
    // -------------------------------------------------------------------------

    @Autowired
    private UserService userService;

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private RedemptionService redemptionService;

    // -------------------------------------------------------------------------
    // View-facing attributes
    // -------------------------------------------------------------------------

    private User user;
    private BigDecimal rewardPointsBalance;
    private String lastUpdated;
    private List<Category> categories;
    private List<Redemption> recentRedemptions;

    // -------------------------------------------------------------------------
    // Action
    // -------------------------------------------------------------------------

    @Override
    public String execute() {
        Subject subject = SecurityUtils.getSubject();

        if (subject == null || !subject.isAuthenticated()) {
            logger.debug("Unauthenticated access to dashboard — redirecting to login");
            return "login";
        }

        Object principal = subject.getPrincipal();
        if (!(principal instanceof User)) {
            logger.warn("Unexpected principal type: {}", principal == null ? "null" : principal.getClass());
            return "login";
        }

        User principal_user = (User) principal;

        // Fetch fresh data from DB
        user = userService.getUserById(principal_user.getId());
        if (user == null) {
            logger.warn("Could not load user with id {} from DB", principal_user.getId());
            return "login";
        }

        rewardPointsBalance = userService.getRewardPointsBalance(user.getId());

        LocalDateTime lastLoginAt = user.getLastLoginAt();
        lastUpdated = lastLoginAt != null
                ? lastLoginAt.format(DISPLAY_FMT)
                : "N/A";

        // Load categories for the Browse by Category section
        categories = catalogService.getAllCategories();
        if (categories == null) {
            categories = Collections.emptyList();
        }

        // Load last 3 redemptions for the Recent Redemptions section
        recentRedemptions = redemptionService.getRedemptionHistory(user.getId(), 1, 3);
        if (recentRedemptions == null) {
            recentRedemptions = Collections.emptyList();
        }

        logger.debug("Dashboard loaded for user '{}', balance={}, categories={}, recentRedemptions={}",
                user.getUsername(), rewardPointsBalance, categories.size(), recentRedemptions.size());
        return SUCCESS;
    }

    // -------------------------------------------------------------------------
    // Getters (Struts 2 / OGNL access from JSP)
    // -------------------------------------------------------------------------

    public User getUser() { return user; }
    public BigDecimal getRewardPointsBalance() { return rewardPointsBalance; }
    public String getLastUpdated() { return lastUpdated; }
    public List<Category> getCategories() { return categories; }
    public List<Redemption> getRecentRedemptions() { return recentRedemptions; }

    // Setter injection fallback for Struts/Spring wiring
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public void setCatalogService(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    public void setRedemptionService(RedemptionService redemptionService) {
        this.redemptionService = redemptionService;
    }
}
