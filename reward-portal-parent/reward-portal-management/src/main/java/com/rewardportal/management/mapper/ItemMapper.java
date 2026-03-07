package com.rewardportal.management.mapper;

import com.rewardportal.db.entity.ItemEntity;
import com.rewardportal.model.dto.ItemDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for converting between ItemEntity and ItemDTO.
 * Handles DTO↔Entity conversions for the management layer, including nested category mapping.
 */
@Mapper(componentModel = "spring", uses = {CategoryMapper.class})
public interface ItemMapper {
    
    /**
     * Convert ItemEntity to ItemDTO, including nested category.
     * @param entity the item entity
     * @return the item DTO
     */
    @Mapping(source = "category", target = "category")
    ItemDTO toDTO(ItemEntity entity);
    
    /**
     * Convert list of ItemEntity to list of ItemDTO.
     * @param entities the list of item entities
     * @return the list of item DTOs
     */
    List<ItemDTO> toDTOList(List<ItemEntity> entities);
    
    /**
     * Convert ItemDTO to ItemEntity, including nested category.
     * @param dto the item DTO
     * @return the item entity
     */
    @Mapping(source = "category", target = "category")
    ItemEntity toEntity(ItemDTO dto);
}
