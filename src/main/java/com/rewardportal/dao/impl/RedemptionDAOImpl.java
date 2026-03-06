package com.rewardportal.dao.impl;

import com.rewardportal.dao.RedemptionDAO;
import com.rewardportal.model.Redemption;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public class RedemptionDAOImpl implements RedemptionDAO {

    @Autowired
    private SessionFactory sessionFactory;

    @Override
    public void save(Redemption redemption) {
        sessionFactory.getCurrentSession().save(redemption);
    }

    @Override
    public List<Redemption> findByUserId(Long userId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Redemption r WHERE r.user.id = :userId ORDER BY r.redeemedAt DESC",
                        Redemption.class)
                .setParameter("userId", userId)
                .list();
    }

    @Override
    public List<Redemption> findByUserId(Long userId, int offset, int limit) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Redemption r WHERE r.user.id = :userId ORDER BY r.redeemedAt DESC",
                        Redemption.class)
                .setParameter("userId", userId)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .list();
    }

    @Override
    public long countByUserId(Long userId) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT COUNT(r) FROM Redemption r WHERE r.user.id = :userId", Long.class)
                .setParameter("userId", userId)
                .uniqueResult();
    }
}
