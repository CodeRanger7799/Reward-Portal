package com.rewardportal.action;

import com.opensymphony.xwork2.ActionSupport;
import com.rewardportal.model.Item;
import com.rewardportal.model.User;
import com.rewardportal.service.CatalogService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

/**
 * Struts 2 action for the item detail page (Requirement 5).
 * <p>
 * Loads a single item by ID and calculates the points difference vs the
 * authenticated user's current balance. Exposes:
 * <ul>
 *   <li>{@code item} — the requested {@link Item}</li>
 *   <li>{@code user} — the authenticated {@link User}</li>
 *   <li>{@code pointsDifference} — pointsRequired - userBalance (negative = can afford)</li>
 *   <li>{@code canRedeem} — true when balance >= pointsRequired</li>
 * </ul>
 */
public class ItemDetailAction extends ActionSupport {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(ItemDetailAction.class);

    @Autowired
    private CatalogService catalogService;

    // Request parameter
    private Long itemId;

    // View-facing attributes
    private Item item;
    private User user;
    private BigDecimal pointsDifference;
    private boolean canRedeem;

    @Override
    public String execute() {
        Subject subject = SecurityUtils.getSubject();

        if (subject == null || !subject.isAuthenticated()) {
            return "login";
        }

        Object principal = subject.getPrincipal();
        if (!(principal instanceof User)) {
            return "login";
        }
        user = (User) principal;

        if (itemId == null) {
            logger.warn("ItemDetailAction called without itemId");
            return "notFound";
        }

        item = catalogService.getItemById(itemId);
        if (item == null || !Boolean.TRUE.equals(item.getAvailable())) {
            logger.warn("Item not found or unavailable: id={}", itemId);
            return "notFound";
        }

        BigDecimal balance = user.getRewardPoints() != null ? user.getRewardPoints() : BigDecimal.ZERO;
        pointsDifference = item.getPointsRequired().subtract(balance);
        canRedeem = balance.compareTo(item.getPointsRequired()) >= 0;

        logger.debug("ItemDetail: itemId={}, user='{}', balance={}, canRedeem={}",
                itemId, user.getUsername(), balance, canRedeem);
        return SUCCESS;
    }

    // Struts 2 parameter injection
    public void setItemId(Long itemId) { this.itemId = itemId; }

    // Getters
    public Item getItem() { return item; }
    public User getUser() { return user; }
    public BigDecimal getPointsDifference() { return pointsDifference; }
    public boolean isCanRedeem() { return canRedeem; }

    // Setter injection fallback
    public void setCatalogService(CatalogService catalogService) {
        this.catalogService = catalogService;
    }
}
