package com.hackerrank.sample.dto.insights;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;

@NullMarked
public record ComparisonInsightsDto(
        Long bestOverallItemId,
        List<AttributeInsightDto> attributeInsights,
        Map<Long, List<ItemInsightMarkDto>> itemMarks
) {
}
