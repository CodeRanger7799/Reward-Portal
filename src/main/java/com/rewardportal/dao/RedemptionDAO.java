package com.rewardportal.dao;

import com.rewardportal.model.Redemption;
import java.util.List;

public interface RedemptionDAO {
    void save(Redemption redemption);
    List<Redemption> findByUserId(Long userId);
    List<Redemption> findByUserId(Long userId, int offset, int limit);
    long countByUserId(Long userId);
}
