package com.hackerrank.sample.dto;

import com.hackerrank.sample.model.ModelCondition;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public record ModelDto(
        @Nullable Long id,
        String name,
        Long brandId,
        BigDecimal price,
        String currencyCode,
        String description,
        String shortDescription,
        Integer rating,
        Integer stockQuantity,
        ModelImageDto primaryImage,
        ModelImageDto thumbnail,
        List<ModelImageDto> images,
        OffsetDateTime releaseDate,
        ModelCondition condition,
        List<ModelAttributeDto> customAttributes
) {
}
