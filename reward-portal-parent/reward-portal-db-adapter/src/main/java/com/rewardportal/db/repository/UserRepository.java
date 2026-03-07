package com.rewardportal.db.repository;

import com.rewardportal.db.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for UserEntity.
 * Provides database access methods for user operations.
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    
    /**
     * Find user by username.
     * 
     * @param username the username to search for
     * @return Optional containing the user if found
     */
    Optional<UserEntity> findByUsername(String username);
    
    /**
     * Find user by username with bank system eagerly loaded.
     * Uses JOIN FETCH to avoid N+1 query problem.
     * 
     * @param username the username to search for
     * @return Optional containing the user with bank system if found
     */
    @Query("SELECT u FROM UserEntity u JOIN FETCH u.bankSystem WHERE u.username = :username")
    Optional<UserEntity> findByUsernameWithBank(@Param("username") String username);
}
