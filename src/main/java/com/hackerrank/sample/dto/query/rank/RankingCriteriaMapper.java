package com.hackerrank.sample.dto.query.rank;

import com.hackerrank.sample.dto.query.QueryableModelAttribute;
import com.hackerrank.sample.model.ModelCondition;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

@NullMarked
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RankingCriteriaMapper {

    public static InternalRankingCriteria toInternal(RankingCriteria dto) {
        validateRequiredFields(dto);

        String normalizedPath = normalizeBlank(dto.path());
        String normalizedValue = normalizeBlank(dto.value());

        validateTarget(dto.targetType(), dto.attribute(), normalizedPath);
        validateValuePresence(dto.op(), normalizedValue);

        return switch (dto.targetType()) {
            case ATTRIBUTE -> mapAttribute(dto.attribute(), dto.op(), dto.weight(), normalizedValue);
            case CUSTOM -> mapCustom(normalizedPath, dto.op(), dto.weight(), normalizedValue);
        };
    }

    private static void validateRequiredFields(RankingCriteria dto) {
        if (dto.targetType() == null) {
            throw new IllegalArgumentException("targetType is required");
        }
        if (dto.op() == null) {
            throw new IllegalArgumentException("op is required");
        }
        if (dto.weight() == null) {
            throw new IllegalArgumentException("weight is required");
        }
    }

    private static void validateTarget(
            RankingTargetType targetType,
            @Nullable QueryableModelAttribute attribute,
            @Nullable String path
    ) {
        switch (targetType) {
            case ATTRIBUTE -> {
                if (attribute == null) {
                    throw new IllegalArgumentException("attribute is required for ATTRIBUTE targetType");
                }
                if (path != null) {
                    throw new IllegalArgumentException("path must be null or blank for ATTRIBUTE targetType");
                }
            }
            case CUSTOM -> {
                if (path == null) {
                    throw new IllegalArgumentException("path is required for CUSTOM targetType");
                }
                if (attribute != null) {
                    throw new IllegalArgumentException("attribute must be null for CUSTOM targetType");
                }
            }
        }
    }

    private static void validateValuePresence(RankingOperation op, @Nullable String value) {
        switch (op) {
            case PREFER_HIGHER, PREFER_LOWER -> {
                if (value != null) {
                    throw new IllegalArgumentException("value must be null or blank for operation " + op);
                }
            }
            case PREFER_EQUALS -> {
                if (value == null) {
                    throw new IllegalArgumentException("value is required for operation " + op);
                }
            }
        }
    }

    private static InternalRankingCriteria mapAttribute(
            @Nullable QueryableModelAttribute attribute,
            RankingOperation op,
            Integer weight,
            @Nullable String value
    ) {
        if (attribute == null) {
            throw new IllegalArgumentException(
                    "attribute is required for targetType " + RankingTargetType.ATTRIBUTE
            );
        }

        if (!attribute.supportsOperation(op)) {
            throw new IllegalArgumentException(
                    "Attribute %s does not support operation %s".formatted(attribute, op)
            );
        }

        return switch (op) {
            case PREFER_HIGHER, PREFER_LOWER ->
                    new InternalRankingCriteria.OrderedAttributeRankingCriteria(attribute, op, weight);
            case PREFER_EQUALS ->
                    mapAttributeEquals(attribute, weight, value);
        };
    }

    private static InternalRankingCriteria mapAttributeEquals(
            QueryableModelAttribute attribute,
            Integer weight,
            @Nullable String value
    ) {
        if (value == null) {
            throw new IllegalArgumentException(
                    "value is required for operation " + RankingOperation.PREFER_EQUALS
            );
        }

        return switch (attribute) {
            case BRAND -> new InternalRankingCriteria.StringEqualsAttributeRankingCriteria(
                    attribute,
                    value,
                    weight
            );
            case CONDITION -> {
                final ModelCondition condition;
                try {
                    condition = ModelCondition.valueOf(value);
                } catch (IllegalArgumentException ex) {
                    throw new IllegalArgumentException("Invalid CONDITION value: " + value, ex);
                }

                yield new InternalRankingCriteria.ConditionEqualsAttributeRankingCriteria(
                        attribute,
                        condition,
                        weight
                );
            }
            case PRICE, RATING, RELEASE_DATE ->
                    throw new IllegalArgumentException(
                            "Attribute %s does not support %s".formatted(attribute, RankingOperation.PREFER_EQUALS)
                    );
        };
    }

    private static InternalRankingCriteria mapCustom(
            @Nullable String path,
            RankingOperation op,
            Integer weight,
            @Nullable String value
    ) {
        if (path == null) {
            throw new IllegalArgumentException(
                    "path is required for targetType " + RankingTargetType.CUSTOM
            );
        }

        return switch (op) {
            case PREFER_HIGHER, PREFER_LOWER ->
                    new InternalRankingCriteria.OrderedCustomRankingCriteria(path, op, weight);
            case PREFER_EQUALS -> {
                if (value == null){
                    throw new IllegalArgumentException(
                            "value is required for PREFER_EQUALS operation"
                    );
                }
                yield new InternalRankingCriteria.StringEqualsCustomRankingCriteria(path, value, weight);
            }
        };
    }

    private static @Nullable String normalizeBlank(@Nullable String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}