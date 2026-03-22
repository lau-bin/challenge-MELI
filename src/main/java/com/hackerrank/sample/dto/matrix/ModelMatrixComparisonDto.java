package com.hackerrank.sample.dto.matrix;

import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public record ModelMatrixComparisonDto(
        List<MatrixColumnDto> columns,
        List<MatrixRowDto> rows
) {
}
