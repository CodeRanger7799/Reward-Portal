/**
 * MapStruct mappers for API Model ↔ DTO conversions.
 * 
 * This package contains MapStruct mapper interfaces that convert between:
 * - API Models (generated from OpenAPI spec) used for frontend communication
 * - DTOs (Data Transfer Objects) used for internal communication with management layer
 * 
 * Mappers:
 * - AuthApiMapper: Login request/response conversions
 * - CatalogApiMapper: Category and item response conversions
 * - RedemptionApiMapper: Redemption request/response conversions
 * - UserApiMapper: User info and redemption history conversions
 * - BankApiMapper: Points update request/response conversions
 */
package com.rewardportal.facade.mapper;
