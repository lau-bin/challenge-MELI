package com.hackerrank.sample.dto.list;

import com.hackerrank.sample.dto.insights.ComparisonInsightsDto;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;

import java.util.List;

@NullMarked
public record ModelListComparisonDto(
        Page<ListItemDto> models,
        @Nullable ComparisonInsightsDto insights
) {
}
