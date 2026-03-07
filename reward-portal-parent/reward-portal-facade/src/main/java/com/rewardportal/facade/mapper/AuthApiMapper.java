package com.rewardportal.facade.mapper;

import com.rewardportal.api.model.LoginRequest;
import com.rewardportal.api.model.LoginResponse;
import com.rewardportal.model.dto.UserDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for converting between Authentication API models and DTOs.
 * Handles conversions for login requests and responses.
 */
@Mapper(componentModel = "spring")
public interface AuthApiMapper {

    /**
     * Convert LoginRequest API model to UserDTO.
     * Maps username and password from the API request to the DTO.
     * 
     * @param loginRequest the API model from frontend
     * @return UserDTO for internal processing
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", source = "password")
    @Mapping(target = "bankSystem", ignore = true)
    @Mapping(target = "rewardPoints", ignore = true)
    @Mapping(target = "accountLocked", ignore = true)
    @Mapping(target = "lockUntil", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lastLoginAt", ignore = true)
    UserDTO toDTO(LoginRequest loginRequest);

    /**
     * Convert UserDTO and token information to LoginResponse API model.
     * Combines user data with JWT token for the authentication response.
     * 
     * @param userDTO the user data transfer object
     * @param token the JWT authentication token
     * @param expiresIn token expiration time in seconds
     * @return LoginResponse API model for frontend
     */
    @Mapping(target = "userId", source = "userDTO.id")
    @Mapping(target = "username", source = "userDTO.username")
    @Mapping(target = "token", source = "token")
    @Mapping(target = "expiresIn", source = "expiresIn")
    LoginResponse toApiModel(UserDTO userDTO, String token, Long expiresIn);
}
