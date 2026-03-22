package com.hackerrank.sample.dto.insights;


import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record AttributeInsightDto(
        String attributeKey,
        InsightKind kind,
        @Nullable Long bestItemId,
        @Nullable Long worstItemId,
        @Nullable String expectedValue,
        @Nullable String bestValue,
        @Nullable String worstValue
) {
}
