package com.hackerrank.sample.service;

import com.hackerrank.sample.dto.list.ModelListComparisonDto;
import com.hackerrank.sample.dto.matrix.ModelMatrixComparisonDto;
import com.hackerrank.sample.dto.query.ModelComparisonMatrixQuery;
import com.hackerrank.sample.dto.query.ModelComparisonSearchQuery;

public interface GetComparisonMatrixQueryHandler {
    ModelMatrixComparisonDto getComparisonMatrix(ModelComparisonMatrixQuery dto);
}
