package com.hackerrank.sample.repository;

import com.hackerrank.sample.dto.PageDataDto;
import com.hackerrank.sample.dto.ScoredProductModelDto;
import com.hackerrank.sample.dto.query.InternalModelComparisonSearchQuery;
import com.hackerrank.sample.dto.query.filter.FilterNode;
import com.hackerrank.sample.dto.query.rank.InternalRankingCriteria;
import com.hackerrank.sample.model.ProductModel;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductModelScoringRepository {
    PageDataDto findAllScored(@Nullable FilterNode filters, List<InternalRankingCriteria> rankingCriteria, Pageable pageable);
}
