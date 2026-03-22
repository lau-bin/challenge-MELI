package com.hackerrank.sample.dto.query;

import com.hackerrank.sample.dto.query.rank.RankingCriteria;
import jakarta.validation.constraints.*;
import org.jspecify.annotations.Nullable;

import java.util.List;

public record ModelComparisonSearchQuery(
        @Nullable  @Size(max = 30) List<RankingCriteria> rankingCriteria,
        @Nullable @Size(max = 30) List<ModelStandardAttribute> tieBreakingOrder,
        @Nullable @Size(max = 60) List<String> includeProperties,
        @Nullable @Size(max = 2_000) String filter,
        @NotNull @Min(1) @Max(100) Integer limit,
        @NotNull @Min(0) @Max(10_000) Long offset,
        @Nullable Boolean includeInsights
) {
}
