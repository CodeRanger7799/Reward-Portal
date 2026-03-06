package com.rewardportal.service;

import com.rewardportal.model.Redemption;
import java.util.List;

public interface RedemptionService {
    /**
     * Redeems an item for a user atomically.
     * Verifies sufficient balance and item availability, deducts points,
     * saves the redemption record, and returns it.
     *
     * @throws InsufficientPointsException if user balance < item points required
     * @throws ItemUnavailableException    if item does not exist or is unavailable
     */
    Redemption redeemItem(Long userId, Long itemId);

    List<Redemption> getRedemptionHistory(Long userId, int page, int pageSize);
    long countByUserId(Long userId);

    // Typed exceptions
    class InsufficientPointsException extends RuntimeException {
        public InsufficientPointsException(String msg) { super(msg); }
    }

    class ItemUnavailableException extends RuntimeException {
        public ItemUnavailableException(String msg) { super(msg); }
    }
}
