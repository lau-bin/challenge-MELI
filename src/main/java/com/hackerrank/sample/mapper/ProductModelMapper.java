package com.hackerrank.sample.mapper;

import com.hackerrank.sample.dto.ModelAttributeDto;
import com.hackerrank.sample.dto.ModelDto;
import com.hackerrank.sample.dto.ModelImageDto;
import com.hackerrank.sample.model.*;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * @apiNote Map between ProductModel and ModelDto, maps root entity and child entities
 */
@Mapper(componentModel = "spring")
public interface ProductModelMapper {

    @Mapping(target = "brandId", source = "brand.id")
    @Mapping(target = "stockQuantity", source = "availability.stockQuantity")
    ModelDto toDto(ProductModel productModel);

    @Mapping(target = "availability", source = ".")
    @Mapping(target = "brand", source = ".")
    @Mapping(target = "audit", ignore = true)
    ProductModel fromDto(ModelDto dto);

    @Mapping(target = "attributeDefinitionId", source = "attributeDefinition.id")
    ModelAttributeDto toDto(ModelAttribute modelAttribute);

    @Mapping(target = "attributeDefinition", source = "attributeDefinitionId")
    @Mapping(target = "productModel", ignore = true)
    @Mapping(target = "audit", ignore = true)
    ModelAttribute fromDto(ModelAttributeDto dto);

    @Mapping(target = "productModel", ignore = true)
    @Mapping(target = "audit", ignore = true)
    ModelImage fromDto(ModelImageDto dto);

    ModelImageDto toDto(ModelImage image);

    default Availability mapAvailability(ModelDto dto) {
        if (dto == null) {
            return null;
        }
        Availability availability = new Availability();
        availability.setStockQuantity(dto.stockQuantity());
        return availability;
    }

    default Brand mapBrand(ModelDto dto) {
        if (dto == null || dto.brandId() == null) {
            return null;
        }
        Brand brand = new Brand();
        brand.setId(dto.brandId());
        return brand;
    }

    default AttributeDefinition map(Long id) {
        if (id == null) {
            return null;
        }
        AttributeDefinition definition = new AttributeDefinition();
        definition.setId(id);
        return definition;
    }
}