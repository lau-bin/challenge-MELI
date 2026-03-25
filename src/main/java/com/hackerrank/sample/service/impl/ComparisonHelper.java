package com.hackerrank.sample.service.impl;

import com.hackerrank.sample.dto.query.QueryableModelAttribute;
import com.hackerrank.sample.dto.query.rank.InternalRankingCriteria;
import com.hackerrank.sample.dto.query.rank.RankingCriteria;
import com.hackerrank.sample.dto.query.rank.RankingOperation;
import com.hackerrank.sample.dto.query.rank.RankingTargetType;
import com.hackerrank.sample.model.AttributeDefinition;
import com.hackerrank.sample.model.ModelAttribute;
import com.hackerrank.sample.model.ProductModel;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Function;

@NullMarked
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ComparisonHelper {

    public record ScoredModel(ProductModel model, Double score) {
    }

    public static List<ScoredModel> scoreModels(
            List<ProductModel> models,
            List<InternalRankingCriteria> rankingCriteria
    ) {
        if (models.isEmpty()) {
            return List.of();
        }

        Map<InternalRankingCriteria, CriterionContext> contextMap =
                buildContexts(models, rankingCriteria);

        return models.stream()
                .map(model -> new ScoredModel(
                        model,
                        calculateScore(model, rankingCriteria, contextMap)
                ))
                .sorted(Comparator.comparing(ScoredModel::score).reversed()
                        .thenComparing(sm -> sm.model().getId(), Comparator.nullsLast(Long::compareTo)))
                .toList();
    }

    private static double calculateScore(
            ProductModel model,
            List<InternalRankingCriteria> rankingCriteria,
            Map<InternalRankingCriteria, CriterionContext> contextMap
    ) {
        double score = 0.0;

        for (var criteria : rankingCriteria) {
            score += scoreCriterion(model, criteria, contextMap.get(criteria));
        }

        return score;
    }

    private static double scoreCriterion(
            ProductModel model,
            InternalRankingCriteria criteria,
            CriterionContext context
    ) {
        return switch (criteria) {
            case InternalRankingCriteria.StringEqualsCustomRankingCriteria c -> handleCriteria(model, c);
            case InternalRankingCriteria.ConditionEqualsAttributeRankingCriteria c -> handleCriteria(model, c);
            case InternalRankingCriteria.StringEqualsAttributeRankingCriteria c -> handleCriteria(model, c);
            case InternalRankingCriteria.OrderedAttributeRankingCriteria c -> handleOrderedAttribute(model, c, context);
            case InternalRankingCriteria.OrderedCustomRankingCriteria c -> handleOrderedCustom(model, c, context);
        };
    }

    private static Map<InternalRankingCriteria, CriterionContext> buildContexts(
            List<ProductModel> models,
            List<InternalRankingCriteria> criteria
    ) {
        Map<InternalRankingCriteria, CriterionContext> map = new HashMap<>();

        for (var c : criteria) {
            if (c instanceof InternalRankingCriteria.OrderedAttributeRankingCriteria attr) {
                map.put(c, buildOrderedAttributeContext(models, attr));
            } else if (c instanceof InternalRankingCriteria.OrderedCustomRankingCriteria custom) {
                map.put(c, buildOrderedCustomContext(models, custom));
            }
        }

        return map;
    }

    private static CriterionContext buildOrderedAttributeContext(
            List<ProductModel> models,
            InternalRankingCriteria.OrderedAttributeRankingCriteria c
    ) {
        List<BigDecimal> values = switch (c.attribute()) {
            case PRICE -> models.stream()
                    .map(ProductModel::getPrice)
                    .filter(Objects::nonNull)
                    .toList();

            case RATING -> models.stream()
                    .map(ProductModel::getRating)
                    .filter(Objects::nonNull)
                    .map(BigDecimal::valueOf)
                    .toList();

            case RELEASE_DATE -> models.stream()
                    .map(ProductModel::getReleaseDate)
                    .filter(Objects::nonNull)
                    .map(ComparisonHelper::toBigDecimal)
                    .toList();

            default -> throw new IllegalArgumentException(
                    "Unsupported ordered attribute: " + c.attribute()
            );
        };

        return buildContextFromValues(values);
    }

    private static CriterionContext buildOrderedCustomContext(
            List<ProductModel> models,
            InternalRankingCriteria.OrderedCustomRankingCriteria c
    ) {
        List<BigDecimal> values = models.stream()
                .map(m -> extractCustomNumericAttributeValue(m, c.path()))
                .filter(Objects::nonNull)
                .toList();

        return buildContextFromValues(values);
    }

    private static CriterionContext buildContextFromValues(List<BigDecimal> values) {
        if (values.isEmpty()) {
            return CriterionContext.empty();
        }

        BigDecimal min = values.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal max = values.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);

        if (min.compareTo(max) == 0) {
            return new CriterionContext(min, max, BigDecimal.ZERO, true);
        }

        BigDecimal range = max.subtract(min);

        return new CriterionContext(min, max, range, false);
    }

    private static int handleCriteria(
            ProductModel model,
            InternalRankingCriteria.StringEqualsCustomRankingCriteria c
    ) {
        return handleCustomCriteria(model, c.path(), attr ->
                c.value().equals(attr.getValue()) ? c.weight() : 0
        );
    }

    private static int handleCriteria(
            ProductModel model,
            InternalRankingCriteria.StringEqualsAttributeRankingCriteria c
    ) {
        return switch (c.attribute()) {
            case BRAND -> Objects.equals(model.getBrand().getCode(), c.value()) ? c.weight() : 0;
            default -> throw new IllegalArgumentException(
                    "Unsupported string equals attribute: " + c.attribute()
            );
        };
    }

    private static int handleCriteria(
            ProductModel model,
            InternalRankingCriteria.ConditionEqualsAttributeRankingCriteria c
    ) {
        return switch (c.attribute()) {
            case CONDITION -> model.getCondition() == c.value() ? c.weight() : 0;
            default -> throw new IllegalArgumentException(
                    "Only CONDITION supported for equals attribute"
            );
        };
    }

    private static double handleOrderedAttribute(
            ProductModel model,
            InternalRankingCriteria.OrderedAttributeRankingCriteria c,
            CriterionContext ctx
    ) {
        BigDecimal value = switch (c.attribute()) {
            case PRICE -> model.getPrice();
            case RATING -> toBigDecimal(model.getRating());
            case RELEASE_DATE -> toBigDecimal(model.getReleaseDate());
            default -> throw new IllegalArgumentException(
                    "Unsupported ordered attribute: " + c.attribute()
            );
        };

        return computeNormalizedScore(value, ctx, c.op(), c.weight());
    }

    private static double handleOrderedCustom(
            ProductModel model,
            InternalRankingCriteria.OrderedCustomRankingCriteria c,
            CriterionContext ctx
    ) {
        BigDecimal value = extractCustomNumericAttributeValue(model, c.path());
        return computeNormalizedScore(value, ctx, c.op(), c.weight());
    }

    private static double computeNormalizedScore(
            @Nullable BigDecimal value,
            CriterionContext ctx,
            RankingOperation op,
            int weight
    ) {
        if (value == null || ctx.isEmpty()) {
            return 0.0;
        }

        if (ctx.allEqual) {
            return weight;
        }

        BigDecimal normalized = value.subtract(ctx.min)
                .divide(ctx.range, 10, RoundingMode.HALF_UP);

        double result = switch (op) {
            case PREFER_HIGHER -> normalized.doubleValue();
            case PREFER_LOWER -> BigDecimal.ONE.subtract(normalized).doubleValue();
            case PREFER_EQUALS -> throw new IllegalArgumentException("Invalid for ordered");
        };

        return weight * result;
    }

    private static int handleCustomCriteria(
            ProductModel model,
            String path,
            Function<ModelAttribute, Integer> fn
    ) {
        return safeList(model.getCustomAttributes()).stream()
                .filter(a -> {
                    AttributeDefinition def = a.getAttributeDefinition();
                    return def != null && path.equals(def.getCode());
                })
                .findFirst()
                .map(fn)
                .orElse(0);
    }

    @Nullable
    private static BigDecimal extractCustomNumericAttributeValue(ProductModel model, String code) {
        return safeList(model.getCustomAttributes()).stream()
                .filter(a -> {
                    AttributeDefinition def = a.getAttributeDefinition();
                    return def != null && code.equals(def.getCode());
                })
                .map(ModelAttribute::getValue)
                .filter(Objects::nonNull)
                .findFirst()
                .map(v -> {
                    try {
                        return new BigDecimal(v);
                    } catch (Exception e) {
                        throw new IllegalArgumentException(
                                "Invalid numeric value for attribute " + code + ": " + v
                        );
                    }
                })
                .orElse(null);
    }

    @Nullable
    private static BigDecimal toBigDecimal(@Nullable Integer value) {
        return value == null ? null : BigDecimal.valueOf(value);
    }

    @Nullable
    private static BigDecimal toBigDecimal(@Nullable OffsetDateTime value) {
        return value == null ? null : BigDecimal.valueOf(value.toInstant().toEpochMilli());
    }

    private static <T> List<T> safeList(@Nullable List<T> list) {
        return list == null ? List.of() : list;
    }

    private record CriterionContext(
            BigDecimal min,
            BigDecimal max,
            @Nullable BigDecimal range,
            boolean allEqual
    ) {
        static CriterionContext empty() {
            return new CriterionContext(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, false);
        }

        boolean isEmpty() {
            return range == null;
        }
    }
}
