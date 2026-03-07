package com.rewardportal.db.repository;

import com.rewardportal.db.entity.LoginAttemptEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA repository for LoginAttemptEntity.
 * Provides database access methods for login attempt tracking.
 */
@Repository
public interface LoginAttemptRepository extends JpaRepository<LoginAttemptEntity, Long> {
    
    /**
     * Find failed login attempts for a username since a given timestamp.
     * Used to implement account lockout policy (5 failed attempts in 15 minutes).
     * 
     * @param username the username to search for
     * @param since the timestamp to search from
     * @return List of failed login attempts since the given time
     */
    @Query("SELECT la FROM LoginAttemptEntity la WHERE la.username = :username " +
           "AND la.success = false AND la.timestamp > :since")
    List<LoginAttemptEntity> findFailedAttemptsSince(
        @Param("username") String username,
        @Param("since") LocalDateTime since
    );
}
