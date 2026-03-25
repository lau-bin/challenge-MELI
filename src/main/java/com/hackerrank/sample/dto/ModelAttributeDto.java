package com.hackerrank.sample.dto;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record ModelAttributeDto(
        @Nullable Long id,
        @Nullable String value,
        Long attributeDefinitionId
) {
}
