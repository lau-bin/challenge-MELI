package com.hackerrank.sample.dto;

import com.hackerrank.sample.model.ProductModel;

public record ScoredProductModelDto(
        ProductModel model,
        double score
) {
}
