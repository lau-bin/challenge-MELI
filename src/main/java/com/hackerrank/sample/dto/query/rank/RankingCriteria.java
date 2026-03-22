package com.hackerrank.sample.dto.query.rank;

import com.hackerrank.sample.dto.query.QueryableModelAttribute;
import jakarta.validation.constraints.*;
import org.jspecify.annotations.Nullable;

public record RankingCriteria(
        @NotNull RankingTargetType targetType,
        @Nullable QueryableModelAttribute attribute,
        @Nullable @Size(max = 100) String path,
        @NotNull @Min(1) @Max(1_000) Integer weight,
        @NotNull RankingOperation op,
        @Nullable @Size(max = 200) String value
) {
}