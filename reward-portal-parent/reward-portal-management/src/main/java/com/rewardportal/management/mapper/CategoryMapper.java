package com.rewardportal.management.mapper;

import com.rewardportal.db.entity.CategoryEntity;
import com.rewardportal.model.dto.CategoryDTO;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * MapStruct mapper for converting between CategoryEntity and CategoryDTO.
 * Handles DTO↔Entity conversions for the management layer.
 */
@Mapper(componentModel = "spring")
public interface CategoryMapper {
    
    /**
     * Convert CategoryEntity to CategoryDTO.
     * @param entity the category entity
     * @return the category DTO
     */
    CategoryDTO toDTO(CategoryEntity entity);
    
    /**
     * Convert list of CategoryEntity to list of CategoryDTO.
     * @param entities the list of category entities
     * @return the list of category DTOs
     */
    List<CategoryDTO> toDTOList(List<CategoryEntity> entities);
    
    /**
     * Convert CategoryDTO to CategoryEntity.
     * @param dto the category DTO
     * @return the category entity
     */
    CategoryEntity toEntity(CategoryDTO dto);
}
