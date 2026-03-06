package com.rewardportal.dao.impl;

import com.rewardportal.dao.LoginAttemptDAO;
import com.rewardportal.model.LoginAttempt;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@Transactional
public class LoginAttemptDAOImpl implements LoginAttemptDAO {

    @Autowired
    private SessionFactory sessionFactory;

    @Override
    public void save(LoginAttempt attempt) {
        sessionFactory.getCurrentSession().save(attempt);
    }

    @Override
    public List<LoginAttempt> findRecentFailedAttempts(String username, LocalDateTime since) {
        return sessionFactory.getCurrentSession()
                .createQuery(
                    "FROM LoginAttempt WHERE username = :username " +
                    "AND success = false AND timestamp >= :since " +
                    "ORDER BY timestamp DESC",
                    LoginAttempt.class)
                .setParameter("username", username)
                .setParameter("since", since)
                .list();
    }

    @Override
    public long countRecentFailures(String username, LocalDateTime since) {
        return sessionFactory.getCurrentSession()
                .createQuery(
                    "SELECT COUNT(la) FROM LoginAttempt la WHERE la.username = :username " +
                    "AND la.success = false AND la.timestamp >= :since",
                    Long.class)
                .setParameter("username", username)
                .setParameter("since", since)
                .uniqueResult();
    }
}
