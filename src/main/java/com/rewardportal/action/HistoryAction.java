package com.rewardportal.action;

import com.opensymphony.xwork2.ActionSupport;
import com.rewardportal.model.Redemption;
import com.rewardportal.model.User;
import com.rewardportal.service.RedemptionService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;

/**
 * Struts 2 action for the paginated redemption history page (Requirement 7).
 * Exposes:
 *   redemptions  – current page of redemption records
 *   currentPage  – 1-based page number
 *   totalPages   – total number of pages
 *   totalCount   – total redemption count
 */
public class HistoryAction extends ActionSupport {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(HistoryAction.class);
    private static final int PAGE_SIZE = 20;

    @Autowired
    private RedemptionService redemptionService;

    // Request parameter
    private int page = 1;

    // View-facing attributes
    private User user;
    private List<Redemption> redemptions;
    private int currentPage;
    private int totalPages;
    private long totalCount;

    @Override
    public String execute() {
        Subject subject = SecurityUtils.getSubject();
        if (subject == null || !subject.isAuthenticated()) return "login";

        Object principal = subject.getPrincipal();
        if (!(principal instanceof User)) return "login";
        user = (User) principal;

        if (page < 1) page = 1;

        totalCount = redemptionService.countByUserId(user.getId());
        totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);
        if (totalPages < 1) totalPages = 1;
        if (page > totalPages) page = totalPages;

        currentPage = page;
        redemptions = redemptionService.getRedemptionHistory(user.getId(), currentPage, PAGE_SIZE);
        if (redemptions == null) redemptions = Collections.emptyList();

        logger.debug("History: user='{}', page={}/{}, total={}", user.getUsername(), currentPage, totalPages, totalCount);
        return SUCCESS;
    }

    public void setPage(int page) { this.page = page; }
    public void setRedemptionService(RedemptionService s) { this.redemptionService = s; }

    public User getUser() { return user; }
    public List<Redemption> getRedemptions() { return redemptions; }
    public int getCurrentPage() { return currentPage; }
    public int getTotalPages() { return totalPages; }
    public long getTotalCount() { return totalCount; }
    public int getPageSize() { return PAGE_SIZE; }
}
