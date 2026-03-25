package com.hackerrank.sample.dto.matrix;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;

@NullMarked
public record MatrixRowDto(
        String attributeCode,
        MatrixRowType type,
        List<MatrixCellDto> cells,
        @Nullable Integer bestColumnIndex,
        @Nullable Integer worstColumnIndex,
        Boolean comparable
) {
}
