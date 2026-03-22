package com.hackerrank.sample.dto;

import jakarta.persistence.Column;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Map;

public record ModelDto(
        @Nullable Long id,
        String name,
        BigDecimal price,
        Currency currency,
        String imageUrlPath,
        String description,
        String shortDescription,
        Integer rating,
        Map<String, AttributeValueDto> customAttributesByCode
) {
}
