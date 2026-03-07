package com.rewardportal.facade.mapper;

import com.rewardportal.api.model.RedemptionRequest;
import com.rewardportal.api.model.RedemptionResponse;
import com.rewardportal.model.dto.RedemptionDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * MapStruct mapper for converting between Redemption API models and DTOs.
 * Handles conversions for redemption requests and responses.
 */
@Mapper(componentModel = "spring")
public interface RedemptionApiMapper {

    /**
     * Convert RedemptionRequest API model to RedemptionDTO.
     * Only maps the itemId, other fields are populated by the service layer.
     * 
     * @param redemptionRequest the API model from frontend
     * @return RedemptionDTO for internal processing
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "item.id", source = "itemId")
    @Mapping(target = "item.category", ignore = true)
    @Mapping(target = "item.name", ignore = true)
    @Mapping(target = "item.description", ignore = true)
    @Mapping(target = "item.imageUrl", ignore = true)
    @Mapping(target = "item.pointsRequired", ignore = true)
    @Mapping(target = "item.available", ignore = true)
    @Mapping(target = "item.createdAt", ignore = true)
    @Mapping(target = "item.updatedAt", ignore = true)
    @Mapping(target = "transactionId", ignore = true)
    @Mapping(target = "pointsDeducted", ignore = true)
    @Mapping(target = "redeemedAt", ignore = true)
    RedemptionDTO toDTO(RedemptionRequest redemptionRequest);

    /**
     * Convert RedemptionDTO to RedemptionResponse API model.
     * Includes remaining points calculation from the user's current balance.
     * 
     * @param redemptionDTO the redemption data transfer object
     * @param remainingPoints the user's remaining points after redemption
     * @return RedemptionResponse API model for frontend
     */
    @Mapping(target = "id", source = "redemptionDTO.id")
    @Mapping(target = "transactionId", source = "redemptionDTO.transactionId")
    @Mapping(target = "itemId", source = "redemptionDTO.item.id")
    @Mapping(target = "itemName", source = "redemptionDTO.item.name")
    @Mapping(target = "pointsDeducted", source = "redemptionDTO.pointsDeducted")
    @Mapping(target = "redeemedAt", source = "redemptionDTO.redeemedAt")
    @Mapping(target = "remainingPoints", source = "remainingPoints")
    RedemptionResponse toApiModel(RedemptionDTO redemptionDTO, BigDecimal remainingPoints);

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
