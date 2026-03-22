package com.hackerrank.sample.dto;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record AttributeValueDto(
        @Nullable Long id,
        String code,
        String name,
        String value,
        String unit,
        Boolean comparable
) {
}
