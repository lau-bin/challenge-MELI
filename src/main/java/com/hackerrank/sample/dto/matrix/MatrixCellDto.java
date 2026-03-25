package com.hackerrank.sample.dto.matrix;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record MatrixCellDto(
        @Nullable Long id,
        @Nullable String value,
        @Nullable String unit
) {
}
