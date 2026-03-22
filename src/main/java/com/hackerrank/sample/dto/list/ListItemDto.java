package com.hackerrank.sample.dto.list;

import com.hackerrank.sample.dto.AttributeValueDto;
import com.hackerrank.sample.dto.query.ModelCondition;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@NullMarked
public record ListItemDto(
        Long id,
        String slug,
        String name,
        @Nullable String shortDescription,
        @Nullable String longDescription,
        @Nullable String brandName,
        @Nullable String brandCode,
        @Nullable BigDecimal price,
        @Nullable String currencyCode,
        @Nullable String mainImageUrl,
        @Nullable List<String> imageUrls,
        @Nullable String thumbnailUrl,
        @Nullable Integer rating,
        @Nullable OffsetDateTime releaseDate,
        @Nullable ModelCondition condition,
        @Nullable OffsetDateTime shippingDate,
        @Nullable Integer stockQuantity,
        Map<String, AttributeValueDto> customAttributesByCode
) {
}
