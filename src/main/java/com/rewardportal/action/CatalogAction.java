package com.rewardportal.action;

import com.opensymphony.xwork2.ActionSupport;
import com.rewardportal.model.Category;
import com.rewardportal.model.Item;
import com.rewardportal.model.User;
import com.rewardportal.service.CatalogService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;

/**
 * Struts 2 action for the reward catalog browsing page.
 * <p>
 * Enforces session check via Apache Shiro — unauthenticated requests are
 * redirected to the login page (result "login"). On success, exposes:
 * <ul>
 *   <li>{@code categories} — all available categories ordered by displayOrder</li>
 *   <li>{@code items} — items belonging to the selected category</li>
 *   <li>{@code selectedCategoryId} — the currently selected category ID</li>
 *   <li>{@code user} — the authenticated {@link User} object</li>
 * </ul>
 */
public class CatalogAction extends ActionSupport {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(CatalogAction.class);

    // -------------------------------------------------------------------------
    // Spring-injected dependency
    // -------------------------------------------------------------------------

    @Autowired
    private CatalogService catalogService;

    // -------------------------------------------------------------------------
    // Request parameter
    // -------------------------------------------------------------------------

    private Long categoryId;

    // -------------------------------------------------------------------------
    // View-facing attributes
    // -------------------------------------------------------------------------

    private List<Category> categories;
    private List<Item> items;
    private Long selectedCategoryId;
    private User user;

    // -------------------------------------------------------------------------
    // Action
    // -------------------------------------------------------------------------

    @Override
    public String execute() {
        Subject subject = SecurityUtils.getSubject();

        if (subject == null || !subject.isAuthenticated()) {
            logger.debug("Unauthenticated access to catalog — redirecting to login");
            return "login";
        }

        Object principal = subject.getPrincipal();
        if (!(principal instanceof User)) {
            logger.warn("Unexpected principal type: {}", principal == null ? "null" : principal.getClass());
            return "login";
        }

        user = (User) principal;

        // Load all categories
        categories = catalogService.getAllCategories();
        if (categories == null) {
            categories = Collections.emptyList();
        }

        // Determine selected category — use request param or default to first
        if (categoryId == null && !categories.isEmpty()) {
            categoryId = categories.get(0).getId();
        }
        selectedCategoryId = categoryId;

        // Load items for the selected category
        if (selectedCategoryId != null) {
            items = catalogService.getItemsByCategory(selectedCategoryId);
        } else {
            items = Collections.emptyList();
        }
        if (items == null) {
            items = Collections.emptyList();
        }

        logger.debug("Catalog loaded for user '{}', categoryId={}, itemCount={}",
                user.getUsername(), selectedCategoryId, items.size());
        return SUCCESS;
    }

    // -------------------------------------------------------------------------
    // Request parameter setter (Struts 2 parameter injection)
    // -------------------------------------------------------------------------

    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    // -------------------------------------------------------------------------
    // Getters (Struts 2 / OGNL access from JSP)
    // -------------------------------------------------------------------------

    public List<Category> getCategories() { return categories; }
    public List<Item> getItems() { return items; }
    public Long getSelectedCategoryId() { return selectedCategoryId; }
    public User getUser() { return user; }

    // Setter injection fallback for Struts/Spring wiring
    public void setCatalogService(CatalogService catalogService) {
        this.catalogService = catalogService;
    }
}
