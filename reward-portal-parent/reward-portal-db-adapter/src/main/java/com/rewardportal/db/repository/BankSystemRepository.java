package com.rewardportal.db.repository;

import com.rewardportal.db.entity.BankSystemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for BankSystemEntity.
 * Provides database access methods for bank system integration.
 */
@Repository
public interface BankSystemRepository extends JpaRepository<BankSystemEntity, Long> {
    
    /**
     * Find bank system by API key.
     * 
     * @param apiKey the API key to search for
     * @return Optional containing the bank system if found
     */
    Optional<BankSystemEntity> findByApiKey(String apiKey);
    
    /**
     * Find active bank system by API key.
     * Only returns bank systems where active = true.
     * 
     * @param apiKey the API key to search for
     * @return Optional containing the active bank system if found
     */
    @Query("SELECT bs FROM BankSystemEntity bs WHERE bs.apiKey = :apiKey AND bs.active = true")
    Optional<BankSystemEntity> findActiveByApiKey(@Param("apiKey") String apiKey);
}
