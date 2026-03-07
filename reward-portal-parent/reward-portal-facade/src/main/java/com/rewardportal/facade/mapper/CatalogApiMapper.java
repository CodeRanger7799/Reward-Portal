package com.rewardportal.facade.mapper;

import com.rewardportal.api.model.CategoryResponse;
import com.rewardportal.api.model.CategorySummary;
import com.rewardportal.api.model.ItemResponse;
import com.rewardportal.model.dto.CategoryDTO;
import com.rewardportal.model.dto.ItemDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

/**
 * MapStruct mapper for converting between Catalog API models and DTOs.
 * Handles conversions for categories and items.
 */
@Mapper(componentModel = "spring")
public interface CatalogApiMapper {

    /**
     * Convert CategoryDTO to CategoryResponse API model.
     * 
     * @param categoryDTO the category data transfer object
     * @return CategoryResponse API model for frontend
     */
    CategoryResponse toApiModel(CategoryDTO categoryDTO);

    /**
     * Convert list of CategoryDTOs to list of CategoryResponse API models.
     * 
     * @param categoryDTOs list of category data transfer objects
     * @return list of CategoryResponse API models for frontend
     */
    List<CategoryResponse> toCategoryApiModelList(List<CategoryDTO> categoryDTOs);

    /**
     * Convert ItemDTO to ItemResponse API model.
     * Handles conversion of nested category and data type transformations.
     * 
     * @param itemDTO the item data transfer object
     * @return ItemResponse API model for frontend
     */
    @Mapping(target = "pointsRequired", source = "pointsRequired")
    @Mapping(target = "imageUrl", source = "imageUrl")
    @Mapping(target = "category", source = "category")
    ItemResponse toApiModel(ItemDTO itemDTO);

    /**
     * Convert list of ItemDTOs to list of ItemResponse API models.
     * 
     * @param itemDTOs list of item data transfer objects
     * @return list of ItemResponse API models for frontend
     */
    List<ItemResponse> toItemApiModelList(List<ItemDTO> itemDTOs);

    /**
     * Convert CategoryDTO to CategorySummary API model.
     * Used for nested category information in item responses.
     * 
     * @param categoryDTO the category data transfer object
     * @return CategorySummary API model for frontend
     */
    CategorySummary toCategorySummary(CategoryDTO categoryDTO);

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
     * Convert String to URI for API response.
     * 
     * @param url String URL from DTO
     * @return URI for API model
     */
    default URI stringToUri(String url) {
        return url != null ? URI.create(url) : null;
    }
}
