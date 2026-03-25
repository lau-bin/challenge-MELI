package com.hackerrank.sample.dto;

import org.springframework.data.domain.Pageable;

import java.util.List;

public record PageDataDto(
        List<ScoredProductModelDto> content,
        Pageable pageable,
        long total
) {
}
