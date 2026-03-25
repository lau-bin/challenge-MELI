package com.hackerrank.sample.dto.list;

import org.jspecify.annotations.Nullable;

public record ListItemAttributeDto(
        @Nullable Long id,
        String code,
        String name,
        @Nullable String unit,
        @Nullable String value,
        Boolean comparable
) {
}
