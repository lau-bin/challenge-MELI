package com.hackerrank.sample.dto.query.rank;

import com.hackerrank.sample.dto.query.QueryableModelAttribute;
import com.hackerrank.sample.dto.query.ModelCondition;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class RankingCriteriaMapper {

    private RankingCriteriaMapper() {
    }

    public static InternalRankingCriteria toInternal(RankingCriteria dto) {
        validateTarget(dto);

        return switch (dto.targetType()) {
            case ATTRIBUTE -> mapAttribute(dto);
            case CUSTOM -> mapCustom(dto);
        };
    }

    private static void validateTarget(RankingCriteria dto) {
        switch (dto.targetType()) {
            case ATTRIBUTE -> {
                if (dto.attribute() == null) {
                    throw new IllegalArgumentException("attribute is required for ATTRIBUTE targetType");
                }
                if (dto.path() != null && !dto.path().isBlank()) {
                    throw new IllegalArgumentException("path must be null or blank for ATTRIBUTE targetType");
                }
            }
            case CUSTOM -> {
                if (dto.path() == null || dto.path().isBlank()) {
                    throw new IllegalArgumentException("path is required for CUSTOM targetType");
                }
                if (dto.attribute() != null) {
                    throw new IllegalArgumentException("attribute must be null for CUSTOM targetType");
                }
            }
        }
    }

    private static InternalRankingCriteria mapAttribute(RankingCriteria dto) {
        var attribute = dto.attribute();
        var op = dto.op();
        if (attribute == null) {
            throw new IllegalArgumentException("Attribute cannot be null with targetType: %s ".formatted(RankingTargetType.ATTRIBUTE.name()));
        }
        if (!attribute.supportsOperation(op)) {
            throw new IllegalArgumentException("Attribute %s does not support operation %s".formatted(attribute, op));
        }

        validateValuePresence(dto);

        return switch (op) {
            case PREFER_HIGHER, PREFER_LOWER ->
                    new InternalRankingCriteria.OrderedAttributeRankingCriteria(attribute, op, dto.weight());
            case PREFER_EQUALS -> mapAttributeEquals(dto, attribute);
        };
    }

    private static InternalRankingCriteria mapAttributeEquals(
            RankingCriteria dto,
            QueryableModelAttribute attribute
    ) {
        return switch (attribute) {
            case BRAND -> new InternalRankingCriteria.OrderedAttributeRankingCriteria(
                    attribute,
                    dto.op(),
                    dto.weight()
            );
            case CONDITION -> {
                ModelCondition condition;
                try {
                    condition = ModelCondition.valueOf(dto.value());
                } catch (IllegalArgumentException ex) {
                    throw new IllegalArgumentException("Invalid CONDITION value: " + dto.value(), ex);
                }

                yield new InternalRankingCriteria.ConditionEqualsAttributeRankingCriteria(
                        attribute,
                        condition,
                        dto.weight()
                );
            }
            case SHIPPING_DAYS, PRICE, RATING, RELEASE_DATE ->
                    throw new IllegalArgumentException("Attribute %s does not support PREFER_EQUALS".formatted(attribute)
                    );
        };
    }

    private static InternalRankingCriteria mapCustom(RankingCriteria dto) {
        validateValuePresence(dto);

        return switch (dto.op()) {
            case PREFER_HIGHER, PREFER_LOWER ->
                    new InternalRankingCriteria.OrderedCustomRankingCriteria(dto.path(), dto.op(), dto.weight());
            case PREFER_EQUALS ->
                    new InternalRankingCriteria.StringEqualsCustomRankingCriteria(dto.path(), dto.value(), dto.weight());
        };
    }

    private static void validateValuePresence(RankingCriteria dto) {
        switch (dto.op()) {
            case PREFER_HIGHER, PREFER_LOWER -> {
                if (dto.value() != null && !dto.value().isBlank()) {
                    throw new IllegalArgumentException("value must be null or blank for operation " + dto.op());
                }
            }
            case PREFER_EQUALS -> {
                if (dto.value() == null || dto.value().isBlank()) {
                    throw new IllegalArgumentException("value is required for operation " + dto.op());
                }
            }
        }
    }
}