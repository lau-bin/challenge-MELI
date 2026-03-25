package com.hackerrank.sample.dto.query;

import com.hackerrank.sample.dto.query.filter.FilterNode;
import com.hackerrank.sample.dto.query.rank.InternalRankingCriteria;
import com.hackerrank.sample.dto.query.rank.RankingCriteria;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.domain.Pageable;

import java.util.List;

@NullMarked
public record InternalModelComparisonSearchQuery(
        List<InternalRankingCriteria> rankingCriteria,
        List<ModelStandardAttribute> tieBreakingOrder,
        List<ModelStandardAttribute> includeAttributes,
        List<String> includeSpecs,
        FilterNode filterNode,
        boolean includeInsights,
        Pageable pageable
) {
}
