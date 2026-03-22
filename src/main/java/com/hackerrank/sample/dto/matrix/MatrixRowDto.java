package com.hackerrank.sample.dto.matrix;

import com.hackerrank.sample.dto.AttributeValueDto;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;

@NullMarked
public record MatrixRowDto(
        String attributeCode,
        MatrixRowType type,
        List<AttributeValueDto> cells,
        @Nullable Integer bestColumnIndex,
        @Nullable Integer worstColumnIndex
) {
}
