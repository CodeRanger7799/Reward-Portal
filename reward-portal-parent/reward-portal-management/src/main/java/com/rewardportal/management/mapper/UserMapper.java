package com.rewardportal.management.mapper;

import com.rewardportal.db.entity.UserEntity;
import com.rewardportal.model.dto.UserDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * MapStruct mapper for converting between UserEntity and UserDTO.
 * Handles DTO↔Entity conversions for the management layer.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {
    
    /**
     * Convert UserEntity to UserDTO.
     * @param entity the user entity
     * @return the user DTO
     */
    UserDTO toDTO(UserEntity entity);
    
    /**
     * Convert list of UserEntity to list of UserDTO.
     * @param entities the list of user entities
     * @return the list of user DTOs
     */
    List<UserDTO> toDTOList(List<UserEntity> entities);
    
    /**
     * Convert UserDTO to UserEntity.
     * @param dto the user DTO
     * @return the user entity
     */
    UserEntity toEntity(UserDTO dto);
    
    /**
     * Update existing UserEntity from UserDTO, ignoring null values.
     * Used for partial updates where only non-null fields should be updated.
     * @param dto the user DTO with updated values
     * @param entity the target user entity to update
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(UserDTO dto, @MappingTarget UserEntity entity);
}
