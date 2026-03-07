package com.rewardportal.facade.mapper;

import com.rewardportal.api.model.PointsUpdateRequest;
import com.rewardportal.api.model.PointsUpdateResponse;
import com.rewardportal.model.dto.UserDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * MapStruct mapper for converting between Bank Integration API models and DTOs.
 * Handles conversions for points update requests and responses.
 */
@Mapper(componentModel = "spring")
public interface BankApiMapper {

    /**
     * Convert PointsUpdateRequest API model to a simple DTO structure.
     * This is a simplified conversion as the service layer handles the actual update logic.
     * 
     * @param request the API model from bank system
     * @return UserDTO with minimal fields populated for processing
     */
    @Mapping(target = "id", source = "userId")
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "bankSystem.id", source = "bankSystemId")
    @Mapping(target = "bankSystem.name", ignore = true)
    @Mapping(target = "bankSystem.apiKey", ignore = true)
    @Mapping(target = "bankSystem.active", ignore = true)
    @Mapping(target = "bankSystem.ipWhitelist", ignore = true)
    @Mapping(target = "bankSystem.createdAt", ignore = true)
    @Mapping(target = "rewardPoints", source = "points")
    @Mapping(target = "accountLocked", ignore = true)
    @Mapping(target = "lockUntil", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lastLoginAt", ignore = true)
    UserDTO toDTO(PointsUpdateRequest request);

    /**
     * Convert points update result to PointsUpdateResponse API model.
     * 
     * @param userId the user ID
     * @param previousBalance the user's balance before the update
     * @param pointsAdded the points added in this update
     * @param newBalance the user's balance after the update
     * @param timestamp the timestamp of the update
     * @return PointsUpdateResponse API model for bank system
     */
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "previousBalance", source = "previousBalance")
    @Mapping(target = "pointsAdded", source = "pointsAdded")
    @Mapping(target = "newBalance", source = "newBalance")
    @Mapping(target = "timestamp", source = "timestamp")
    PointsUpdateResponse toApiModel(Long userId, BigDecimal previousBalance, 
                                    BigDecimal pointsAdded, BigDecimal newBalance, 
                                    LocalDateTime timestamp);

    /**
     * Convert Double to BigDecimal for DTO.
     * 
     * @param value Double value from API model
     * @return BigDecimal value for DTO
     */
    default BigDecimal doubleToBigDecimal(Double value) {
        return value != null ? BigDecimal.valueOf(value) : null;
    }

    /**
     * Convert BigDecimal to Double for API response.
     * 
     * @param value BigDecimal value from DTO
     * @return Double value for API model
     */
    default Double bigDecimalToDouble(BigDecimal value) {
        return value != null ? value.doubleValue() : null;
    }

    /**
     * Convert LocalDateTime to OffsetDateTime for API response.
     * Uses UTC timezone for consistency.
     * 
     * @param localDateTime LocalDateTime from DTO
     * @return OffsetDateTime for API model
     */
    default OffsetDateTime localDateTimeToOffsetDateTime(LocalDateTime localDateTime) {
        return localDateTime != null ? localDateTime.atOffset(ZoneOffset.UTC) : null;
    }
}
