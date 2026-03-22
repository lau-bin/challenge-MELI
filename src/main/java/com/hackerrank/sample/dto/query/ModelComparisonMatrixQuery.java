package com.hackerrank.sample.dto.query;

import com.hackerrank.sample.dto.query.rank.RankingCriteria;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.util.List;

public record ModelComparisonMatrixQuery(
        @Nullable  @Size(max = 30) List<RankingCriteria> rankingCriteria,
        @Nullable @Size(max = 30) List<ModelStandardAttribute> tieBreakingOrder,
        @Nullable @Size(max = 60) List<String> includeProperties,
        @NotNull @Size(min = 2, max = 100) List<Long> itemIds,
        @Nullable Boolean includeInsights
) {
}
