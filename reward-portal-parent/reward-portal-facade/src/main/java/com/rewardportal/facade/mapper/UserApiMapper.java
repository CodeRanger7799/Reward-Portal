package com.rewardportal.facade.mapper;

import com.rewardportal.api.model.RedemptionHistoryItem;
import com.rewardportal.api.model.RedemptionHistoryResponse;
import com.rewardportal.api.model.UserInfoResponse;
import com.rewardportal.model.dto.RedemptionDTO;
import com.rewardportal.model.dto.UserDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

/**
 * MapStruct mapper for converting between User API models and DTOs.
 * Handles conversions for user information and redemption history.
 */
@Mapper(componentModel = "spring")
public interface UserApiMapper {

    /**
     * Convert UserDTO to UserInfoResponse API model.
     * 
     * @param userDTO the user data transfer object
     * @return UserInfoResponse API model for frontend
     */
    @Mapping(target = "id", source = "id")
    @Mapping(target = "username", source = "username")
    @Mapping(target = "rewardPoints", source = "rewardPoints")
    @Mapping(target = "accountLocked", source = "accountLocked")
    @Mapping(target = "lastLoginAt", source = "lastLoginAt")
    @Mapping(target = "bankName", source = "bankSystem.name")
    UserInfoResponse toApiModel(UserDTO userDTO);

    /**
     * Convert Page of RedemptionDTOs to RedemptionHistoryResponse API model.
     * 
     * @param redemptionPage paginated redemption data
     * @return RedemptionHistoryResponse API model for frontend
     */
    default RedemptionHistoryResponse toRedemptionHistoryResponse(Page<RedemptionDTO> redemptionPage) {
        if (redemptionPage == null) {
            return null;
        }

        RedemptionHistoryResponse response = new RedemptionHistoryResponse();
        response.setContent(toRedemptionHistoryItems(redemptionPage.getContent()));
        response.setPage(redemptionPage.getNumber());
        response.setSize(redemptionPage.getSize());
        response.setTotalElements((long) redemptionPage.getTotalElements());
        response.setTotalPages(redemptionPage.getTotalPages());
        
        return response;
    }

    /**
     * Convert list of RedemptionDTOs to list of RedemptionHistoryItem API models.
     * 
     * @param redemptionDTOs list of redemption data transfer objects
     * @return list of RedemptionHistoryItem API models
     */
    List<RedemptionHistoryItem> toRedemptionHistoryItems(List<RedemptionDTO> redemptionDTOs);

    /**
     * Convert RedemptionDTO to RedemptionHistoryItem API model.
     * 
     * @param redemptionDTO the redemption data transfer object
     * @return RedemptionHistoryItem API model for frontend
     */
    @Mapping(target = "id", source = "id")
    @Mapping(target = "transactionId", source = "transactionId")
    @Mapping(target = "itemName", source = "item.name")
    @Mapping(target = "pointsDeducted", source = "pointsDeducted")
    @Mapping(target = "redeemedAt", source = "redeemedAt")
    RedemptionHistoryItem toRedemptionHistoryItem(RedemptionDTO redemptionDTO);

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
