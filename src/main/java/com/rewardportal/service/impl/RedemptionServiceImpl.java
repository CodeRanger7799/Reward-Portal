package com.rewardportal.service.impl;

import com.rewardportal.dao.ItemDAO;
import com.rewardportal.dao.RedemptionDAO;
import com.rewardportal.dao.UserDAO;
import com.rewardportal.model.Item;
import com.rewardportal.model.Redemption;
import com.rewardportal.model.User;
import com.rewardportal.service.RedemptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Transactional
public class RedemptionServiceImpl implements RedemptionService {

    private static final Logger logger = LoggerFactory.getLogger(RedemptionServiceImpl.class);
    private static final DateTimeFormatter TXN_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final AtomicInteger SEQ = new AtomicInteger(1);

    @Autowired private UserDAO userDAO;
    @Autowired private ItemDAO itemDAO;
    @Autowired private RedemptionDAO redemptionDAO;

    @Override
    public Redemption redeemItem(Long userId, Long itemId) {
        // Load user
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new ItemUnavailableException("User not found: " + userId);
        }

        // Load item and check availability
        Item item = itemDAO.findById(itemId);
        if (item == null || !Boolean.TRUE.equals(item.getAvailable())) {
            throw new ItemUnavailableException("Item not available: " + itemId);
        }

        // Check balance
        BigDecimal balance = user.getRewardPoints() != null ? user.getRewardPoints() : BigDecimal.ZERO;
        if (balance.compareTo(item.getPointsRequired()) < 0) {
            throw new InsufficientPointsException(
                    "Insufficient points: need " + item.getPointsRequired() + ", have " + balance);
        }

        // Deduct points atomically
        BigDecimal newBalance = balance.subtract(item.getPointsRequired());
        user.setRewardPoints(newBalance);
        userDAO.update(user);

        // Build redemption record
        Redemption redemption = new Redemption();
        redemption.setUser(user);
        redemption.setItem(item);
        redemption.setTransactionId(generateTransactionId());
        redemption.setPointsDeducted(item.getPointsRequired());
        redemption.setRedeemedAt(LocalDateTime.now());
        redemptionDAO.save(redemption);

        logger.info("Redemption: user={}, item='{}', txn={}, pointsDeducted={}, newBalance={}",
                user.getUsername(), item.getName(), redemption.getTransactionId(),
                item.getPointsRequired(), newBalance);

        return redemption;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Redemption> getRedemptionHistory(Long userId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return redemptionDAO.findByUserId(userId, offset, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByUserId(Long userId) {
        return redemptionDAO.countByUserId(userId);
    }

    /** Generates TXN_YYYYMMDD_NNNNNN format transaction ID. */
    private String generateTransactionId() {
        String date = LocalDateTime.now().format(TXN_DATE_FMT);
        int seq = SEQ.getAndIncrement() % 1_000_000;
        return String.format("TXN_%s_%06d", date, seq);
    }
}
