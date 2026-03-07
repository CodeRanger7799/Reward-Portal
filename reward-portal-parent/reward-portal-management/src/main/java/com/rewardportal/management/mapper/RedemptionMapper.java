package com.rewardportal.management.mapper;

import com.rewardportal.db.entity.RedemptionEntity;
import com.rewardportal.model.dto.RedemptionDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for converting between RedemptionEntity and RedemptionDTO.
 * Handles DTO↔Entity conversions for the management layer, including nested user and item mapping.
 */
@Mapper(componentModel = "spring", uses = {UserMapper.class, ItemMapper.class})
public interface RedemptionMapper {
    
    /**
     * Convert RedemptionEntity to RedemptionDTO, including nested user and item.
     * @param entity the redemption entity
     * @return the redemption DTO
     */
    @Mapping(source = "user", target = "user")
    @Mapping(source = "item", target = "item")
    RedemptionDTO toDTO(RedemptionEntity entity);
    
    /**
     * Convert list of RedemptionEntity to list of RedemptionDTO.
     * @param entities the list of redemption entities
     * @return the list of redemption DTOs
     */
    List<RedemptionDTO> toDTOList(List<RedemptionEntity> entities);
    
    /**
     * Convert RedemptionDTO to RedemptionEntity, including nested user and item.
     * @param dto the redemption DTO
     * @return the redemption entity
     */
    @Mapping(source = "user", target = "user")
    @Mapping(source = "item", target = "item")
    RedemptionEntity toEntity(RedemptionDTO dto);
}
