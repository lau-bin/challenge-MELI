package com.hackerrank.sample.dto.query;

import com.hackerrank.sample.dto.query.rank.RankingCriteria;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.util.List;

@Schema(
        description = "Query for comparing a fixed set of models in matrix format",
        example = """
{
  "rankingCriteria": [
    {
      "targetType": "ATTRIBUTE",
      "attribute": "PRICE",
      "path": null,
      "weight": 500,
      "op": "PREFER_LOWER",
      "value": null
    },
    {
      "targetType": "CUSTOM",
      "attribute": null,
      "path": "VRAM",
      "weight": 700,
      "op": "PREFER_HIGHER",
      "value": null
    },
    {
      "targetType": "CUSTOM",
      "attribute": null,
      "path": "BOOST_CLOCK",
      "weight": 600,
      "op": "PREFER_HIGHER",
      "value": null
    },
    {
      "targetType": "CUSTOM",
      "attribute": null,
      "path": "TDP",
      "weight": 250,
      "op": "PREFER_LOWER",
      "value": null
    }
  ],
  "tieBreakingOrder": [
    "PRICE",
    "RATING"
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
    "DLSS",
    "RAY_TRACING"
  ],
  "itemIds": [7, 8, 9],
  "includeInsights": true
}
"""
)
public record ModelComparisonMatrixQuery(
        @Nullable @Size(max = 30) List<RankingCriteria> rankingCriteria,
        @Nullable @Size(max = 30) List<ModelStandardAttribute> tieBreakingOrder,
        @Nullable @Size(max = 30) List<ModelStandardAttribute> includeAttributes,
        @Nullable @Size(max = 30) List<String> includeCustomAttributes,
        @NotNull @Size(min = 2, max = 100) List<Long> itemIds,
        boolean includeInsights
) {
}
