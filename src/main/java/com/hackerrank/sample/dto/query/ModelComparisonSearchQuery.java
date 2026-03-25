package com.hackerrank.sample.dto.query;

import com.hackerrank.sample.dto.query.rank.RankingCriteria;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.jspecify.annotations.Nullable;

import java.util.List;

@Schema(
        description = "Query for comparing models in list (ranking) mode",
        example = """
{
  "rankingCriteria": [
    {
      "targetType": "ATTRIBUTE",
      "attribute": "PRICE",
      "path": null,
      "weight": 1000,
      "op": "PREFER_LOWER",
      "value": null
    },
    {
      "targetType": "ATTRIBUTE",
      "attribute": "RATING",
      "path": null,
      "weight": 400,
      "op": "PREFER_HIGHER",
      "value": null
    },
    {
      "targetType": "CUSTOM",
      "attribute": null,
      "path": "VRAM",
      "weight": 500,
      "op": "PREFER_HIGHER",
      "value": null
    },
    {
      "targetType": "CUSTOM",
      "attribute": null,
      "path": "TDP",
      "weight": 200,
      "op": "PREFER_LOWER",
      "value": null
    }
  ],
  "tieBreakingOrder": [
    "PRICE",
    "RATING",
    "RELEASE_DATE"
  ],
  "includeAttributes": [
    "PRICE",
    "RATING",
    "BRAND",
    "SHORT_DESCRIPTION"
  ],
  "includeCustomAttributes": [
    "VRAM",
    "BOOST_CLOCK",
    "TDP",
    "DLSS"
  ],
  "filter": "attr.PRICE=le=800;attr.BRAND==NVIDIA",
  "pageNumber": 0,
  "pageSize": 10,
  "includeInsights": false
}
"""
)
public record ModelComparisonSearchQuery(
        @Nullable @Size(max = 30) List<RankingCriteria> rankingCriteria,
        @Nullable @Size(max = 30) List<ModelStandardAttribute> tieBreakingOrder,
        @Nullable @Size(max = 30) List<ModelStandardAttribute> includeAttributes,
        @Nullable @Size(max = 30) List<String> includeCustomAttributes,
        @Nullable @Size(max = 2_000) String filter,
        @NotNull @Min(1) @Max(100) int pageSize,
        @NotNull @Min(0) @Max(10_000) int pageNumber,
        boolean includeInsights
) {
}
