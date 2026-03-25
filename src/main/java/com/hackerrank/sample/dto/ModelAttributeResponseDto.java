package com.hackerrank.sample.dto;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record ModelAttributeResponseDto(
        @Nullable Long id,
        String code,
        String name,
        @Nullable String unit,
        Boolean comparable,
        String value
) {
}
