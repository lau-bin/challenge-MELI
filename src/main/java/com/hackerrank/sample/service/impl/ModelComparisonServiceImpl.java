package com.hackerrank.sample.service.impl;

import com.hackerrank.sample.dto.list.ModelListComparisonDto;
import com.hackerrank.sample.dto.matrix.ModelMatrixComparisonDto;
import com.hackerrank.sample.dto.query.ModelComparisonMatrixQuery;
import com.hackerrank.sample.dto.query.ModelComparisonSearchQuery;
import com.hackerrank.sample.service.ModelComparisonService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ModelComparisonServiceImpl implements ModelComparisonService {

    public ModelMatrixComparisonDto getComparisonMatrix(ModelComparisonMatrixQuery dto) {
        return null;
    }

    public ModelListComparisonDto getComparisonList(ModelComparisonSearchQuery dto) {
        return null;
    }
}
