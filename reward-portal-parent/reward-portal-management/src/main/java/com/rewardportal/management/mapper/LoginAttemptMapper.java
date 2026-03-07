package com.rewardportal.management.mapper;

import com.rewardportal.db.entity.LoginAttemptEntity;
import com.rewardportal.model.dto.LoginAttemptDTO;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * MapStruct mapper for converting between LoginAttemptEntity and LoginAttemptDTO.
 * Handles DTO↔Entity conversions for the management layer.
 */
@Mapper(componentModel = "spring")
public interface LoginAttemptMapper {
    
    /**
     * Convert LoginAttemptEntity to LoginAttemptDTO.
     * @param entity the login attempt entity
     * @return the login attempt DTO
     */
    LoginAttemptDTO toDTO(LoginAttemptEntity entity);
    
    /**
     * Convert list of LoginAttemptEntity to list of LoginAttemptDTO.
     * @param entities the list of login attempt entities
     * @return the list of login attempt DTOs
     */
    List<LoginAttemptDTO> toDTOList(List<LoginAttemptEntity> entities);
    
    /**
     * Convert LoginAttemptDTO to LoginAttemptEntity.
     * @param dto the login attempt DTO
     * @return the login attempt entity
     */
    LoginAttemptEntity toEntity(LoginAttemptDTO dto);
}
