package com.rewardportal.management.mapper;

import com.rewardportal.db.entity.BankSystemEntity;
import com.rewardportal.model.dto.BankSystemDTO;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * MapStruct mapper for converting between BankSystemEntity and BankSystemDTO.
 * Handles DTO↔Entity conversions for the management layer.
 */
@Mapper(componentModel = "spring")
public interface BankSystemMapper {
    
    /**
     * Convert BankSystemEntity to BankSystemDTO.
     * @param entity the bank system entity
     * @return the bank system DTO
     */
    BankSystemDTO toDTO(BankSystemEntity entity);
    
    /**
     * Convert list of BankSystemEntity to list of BankSystemDTO.
     * @param entities the list of bank system entities
     * @return the list of bank system DTOs
     */
    List<BankSystemDTO> toDTOList(List<BankSystemEntity> entities);
    
    /**
     * Convert BankSystemDTO to BankSystemEntity.
     * @param dto the bank system DTO
     * @return the bank system entity
     */
    BankSystemEntity toEntity(BankSystemDTO dto);
}
