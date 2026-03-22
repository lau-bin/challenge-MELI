package com.hackerrank.sample.dto.insights;

import org.jspecify.annotations.NullMarked;

@NullMarked
public record ItemInsightMarkDto(
        InsightKind kind,
        String attributeKey
) {
}
