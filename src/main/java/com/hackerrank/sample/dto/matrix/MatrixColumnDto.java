package com.hackerrank.sample.dto.matrix;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record MatrixColumnDto(
        Long itemId,
        String itemName,
        @Nullable String thumbnailUrl,
        @Nullable Double score
) {
}
