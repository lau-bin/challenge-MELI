package com.hackerrank.sample.dto.query;

import com.hackerrank.sample.dto.query.rank.InternalRankingCriteria;
import com.hackerrank.sample.dto.query.rank.RankingCriteria;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public record InternalModelComparisonMatrixQuery(
        List<InternalRankingCriteria> rankingCriteria,
        List<ModelStandardAttribute> tieBreakingOrder,
        List<ModelStandardAttribute> includeAttributes,
        List<String> includeSpecs,
        List<Long> itemIds,
        boolean includeInsights
) {
}
