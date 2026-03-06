package com.rewardportal.action;

import com.opensymphony.xwork2.ActionSupport;
import com.rewardportal.model.Item;
import com.rewardportal.model.Redemption;
import com.rewardportal.model.User;
import com.rewardportal.service.CatalogService;
import com.rewardportal.service.RedemptionService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Handles item redemption (Requirement 6).
 *
 * GET  /redeem?itemId=X  → shows confirmation page (confirm result)
 * POST /redeem           → processes redemption (success → confirmation page with txn details)
 *
 * Results:
 *   confirm  – show confirmation modal/page before final submit
 *   success  – redemption complete, forward to redemption-confirmation.jsp
 *   error    – insufficient points or item unavailable, back to item detail
 *   login    – unauthenticated
 */
public class RedemptionAction extends ActionSupport {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(RedemptionAction.class);

    @Autowired private RedemptionService redemptionService;
    @Autowired private CatalogService catalogService;

    // Request parameters
    private Long itemId;
    private boolean confirmed; // true when user clicked "Confirm Redeem"

    // View-facing attributes
    private User user;
    private Item item;
    private Redemption redemption;
    private String errorMessage;

    // ── Show confirmation page (GET) ─────────────────────────────────────────
    public String confirm() {
        if (!authenticate()) return "login";

        if (itemId == null) return "notFound";

        item = catalogService.getItemById(itemId);
        if (item == null || !Boolean.TRUE.equals(item.getAvailable())) return "notFound";

        return "confirm";
    }

    // ── Process redemption (POST) ─────────────────────────────────────────────
    @Override
    public String execute() {
        if (!authenticate()) return "login";

        if (itemId == null) {
            errorMessage = "No item specified.";
            return ERROR;
        }

        try {
            redemption = redemptionService.redeemItem(user.getId(), itemId);
            // Reload item for display
            item = redemption.getItem();
            // Refresh user balance on the principal object
            user.setRewardPoints(
                user.getRewardPoints().subtract(redemption.getPointsDeducted()));
            return SUCCESS;

        } catch (RedemptionService.InsufficientPointsException e) {
            logger.warn("Insufficient points: userId={}, itemId={}", user.getId(), itemId);
            errorMessage = "You don't have enough points to redeem this item.";
            item = catalogService.getItemById(itemId);
            return ERROR;

        } catch (RedemptionService.ItemUnavailableException e) {
            logger.warn("Item unavailable: itemId={}", itemId);
            errorMessage = "This item is no longer available.";
            return ERROR;
        }
    }

    // ── Auth helper ───────────────────────────────────────────────────────────
    private boolean authenticate() {
        Subject subject = SecurityUtils.getSubject();
        if (subject == null || !subject.isAuthenticated()) return false;
        Object principal = subject.getPrincipal();
        if (!(principal instanceof User)) return false;
        user = (User) principal;
        return true;
    }

    // Setters
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public void setConfirmed(boolean confirmed) { this.confirmed = confirmed; }
    public void setRedemptionService(RedemptionService s) { this.redemptionService = s; }
    public void setCatalogService(CatalogService s) { this.catalogService = s; }

    // Getters
    public User getUser() { return user; }
    public Item getItem() { return item; }
    public Redemption getRedemption() { return redemption; }
    public String getErrorMessage() { return errorMessage; }
    public Long getItemId() { return itemId; }
}
