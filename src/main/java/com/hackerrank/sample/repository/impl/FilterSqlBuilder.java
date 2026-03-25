package com.hackerrank.sample.repository.impl;

import com.hackerrank.sample.dto.query.filter.FilterNode;
import com.hackerrank.sample.dto.query.filter.FilterNodeValue;
import com.hackerrank.sample.dto.query.filter.FilterOperation;
import com.hackerrank.sample.exception.BadRequestException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@NullMarked
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Component
public final class FilterSqlBuilder {

    public FilterSqlParts build(@Nullable FilterNode node, String rootAlias) {
        if (node == null) {
            return new FilterSqlParts("", Map.of());
        }

        AtomicInteger counter = new AtomicInteger(0);
        Map<String, Object> params = new LinkedHashMap<>();
        String expression = buildExpression(node, rootAlias, params, counter);

        if (expression.isBlank()) {
            return new FilterSqlParts("", params);
        }

        return new FilterSqlParts("\n  and (" + expression + ")", params);
    }

    private String buildExpression(
            FilterNode node,
            String rootAlias,
            Map<String, Object> params,
            AtomicInteger counter
    ) {
        return switch (node) {
            case FilterNode.FilterGroup group ->
                    buildGroupExpression(group, rootAlias, params, counter);
            case FilterNode.AttributeFilterNode attributeNode ->
                    buildAttributeFilterExpression(attributeNode, rootAlias, params, counter);
            case FilterNode.SpecFilterNode specNode ->
                    buildSpecFilterExpression(specNode, rootAlias, params, counter);
        };
    }

    private String buildGroupExpression(
            FilterNode.FilterGroup group,
            String rootAlias,
            Map<String, Object> params,
            AtomicInteger counter
    ) {
        if (group.children() == null || group.children().isEmpty()) {
            return "";
        }

        String delimiter = switch (group.operator()) {
            case AND -> " and ";
            case OR -> " or ";
        };

        List<String> childExpressions = group.children().stream()
                .map(child -> buildExpression(child, rootAlias, params, counter))
                .filter(s -> !s.isBlank())
                .toList();

        if (childExpressions.isEmpty()) {
            return "";
        }

        if (childExpressions.size() == 1) {
            return childExpressions.getFirst();
        }

        return childExpressions.stream()
                .collect(Collectors.joining(delimiter, "(", ")"));
    }

    private String buildAttributeFilterExpression(
            FilterNode.AttributeFilterNode node,
            String rootAlias,
            Map<String, Object> params,
            AtomicInteger counter
    ) {
        if (!node.isValidCombination()) {
            throw new BadRequestException("Invalid attribute filter combination: " + node);
        }

        return switch (node.attribute()) {
            case PRICE -> buildSimpleComparisonExpression(
                    rootAlias + ".price", node.op(), node.value(), params, counter, ValueType.NUMERIC
            );
            case RATING -> buildSimpleComparisonExpression(
                    rootAlias + ".rating", node.op(), node.value(), params, counter, ValueType.NUMERIC
            );
            case RELEASE_DATE -> buildDateComparisonExpression(
                    rootAlias + ".release_date", node.op(), node.value(), params, counter
            );
            case CONDITION -> buildConditionComparisonExpression(
                    rootAlias + ".condition", node.op(), node.value(), params, counter
            );
            case BRAND -> buildBrandComparisonExpression(
                    rootAlias, node.op(), node.value(), params, counter
            );
        };
    }

    private String buildSpecFilterExpression(
            FilterNode.SpecFilterNode node,
            String rootAlias,
            Map<String, Object> params,
            AtomicInteger counter
    ) {
        if (!node.isValidCombination()) {
            throw new BadRequestException("Invalid spec filter combination: " + node);
        }

        int idx = counter.incrementAndGet();
        String attributeCodeParam = "attributeCode" + idx;
        params.put(attributeCodeParam, node.specPath());

        return switch (node.op()) {
            case EXISTS -> """
                    exists (
                        select 1
                        from model_attribute ma
                        join attribute_definition ad on ad.id = ma.definition_id
                        where ma.product_model_id = %s.id
                          and ad.code = :%s
                    )
                    """.formatted(rootAlias, attributeCodeParam);

            case NOT_EXISTS -> """
                    not exists (
                        select 1
                        from model_attribute ma
                        join attribute_definition ad on ad.id = ma.definition_id
                        where ma.product_model_id = %s.id
                          and ad.code = :%s
                    )
                    """.formatted(rootAlias, attributeCodeParam);

            case EQ, GT, GTE, LT, LTE, IN -> {
                String predicate = buildSpecValuePredicate(
                        "ma.attribute_value",
                        node.op(),
                        node.value(),
                        params,
                        counter
                );

                yield """
                        exists (
                            select 1
                            from model_attribute ma
                            join attribute_definition ad on ad.id = ma.definition_id
                            where ma.product_model_id = %s.id
                              and ad.code = :%s
                              and %s
                        )
                        """.formatted(rootAlias, attributeCodeParam, predicate);
            }

            case NE, NOT_IN -> {
                String predicate = buildSpecValuePredicate(
                        "ma.attribute_value",
                        node.op(),
                        node.value(),
                        params,
                        counter
                );

                yield """
                        not exists (
                            select 1
                            from model_attribute ma
                            join attribute_definition ad on ad.id = ma.definition_id
                            where ma.product_model_id = %s.id
                              and ad.code = :%s
                              and %s
                        )
                        """.formatted(rootAlias, attributeCodeParam, predicate);
            }
        };
    }

    private String buildBrandComparisonExpression(
            String rootAlias,
            FilterOperation op,
            FilterNodeValue value,
            Map<String, Object> params,
            AtomicInteger counter
    ) {
        if (op == FilterOperation.EXISTS) {
            return rootAlias + ".brand_id is not null";
        }
        if (op == FilterOperation.NOT_EXISTS) {
            return rootAlias + ".brand_id is null";
        }

        String predicate = buildStringValuePredicate("br.code", op, value, params, counter);

        return switch (op) {
            case NE, NOT_IN -> """
                    not exists (
                        select 1
                        from brand br
                        where br.id = %s.brand_id
                          and %s
                    )
                    """.formatted(rootAlias, predicate);
            default -> """
                    exists (
                        select 1
                        from brand br
                        where br.id = %s.brand_id
                          and %s
                    )
                    """.formatted(rootAlias, predicate);
        };
    }

    private String buildSimpleComparisonExpression(
            String column,
            FilterOperation op,
            FilterNodeValue value,
            Map<String, Object> params,
            AtomicInteger counter,
            ValueType valueType
    ) {
        return switch (op) {
            case EXISTS -> column + " is not null";
            case NOT_EXISTS -> column + " is null";
            case EQ -> column + " = :" + bindSingleValue(value, params, counter, valueType);
            case NE -> column + " <> :" + bindSingleValue(value, params, counter, valueType);
            case GT -> column + " > :" + bindSingleValue(value, params, counter, valueType);
            case GTE -> column + " >= :" + bindSingleValue(value, params, counter, valueType);
            case LT -> column + " < :" + bindSingleValue(value, params, counter, valueType);
            case LTE -> column + " <= :" + bindSingleValue(value, params, counter, valueType);
            case IN -> column + " in (:" + bindCollectionValue(value, params, counter, valueType) + ")";
            case NOT_IN -> column + " not in (:" + bindCollectionValue(value, params, counter, valueType) + ")";
        };
    }

    private String buildDateComparisonExpression(
            String column,
            FilterOperation op,
            FilterNodeValue value,
            Map<String, Object> params,
            AtomicInteger counter
    ) {
        return switch (op) {
            case EXISTS -> column + " is not null";
            case NOT_EXISTS -> column + " is null";
            case EQ -> "cast(" + column + " as date) = :" + bindSingleValue(value, params, counter, ValueType.DATE);
            case NE -> "cast(" + column + " as date) <> :" + bindSingleValue(value, params, counter, ValueType.DATE);
            case GT -> "cast(" + column + " as date) > :" + bindSingleValue(value, params, counter, ValueType.DATE);
            case GTE -> "cast(" + column + " as date) >= :" + bindSingleValue(value, params, counter, ValueType.DATE);
            case LT -> "cast(" + column + " as date) < :" + bindSingleValue(value, params, counter, ValueType.DATE);
            case LTE -> "cast(" + column + " as date) <= :" + bindSingleValue(value, params, counter, ValueType.DATE);
            case IN -> "cast(" + column + " as date) in (:" + bindCollectionValue(value, params, counter, ValueType.DATE) + ")";
            case NOT_IN -> "cast(" + column + " as date) not in (:" + bindCollectionValue(value, params, counter, ValueType.DATE) + ")";
        };
    }

    private String buildConditionComparisonExpression(
            String column,
            FilterOperation op,
            FilterNodeValue value,
            Map<String, Object> params,
            AtomicInteger counter
    ) {
        return switch (op) {
            case EXISTS -> column + " is not null";
            case NOT_EXISTS -> column + " is null";
            case EQ -> column + " = :" + bindSingleValue(value, params, counter, ValueType.CONDITION);
            case NE -> column + " <> :" + bindSingleValue(value, params, counter, ValueType.CONDITION);
            case IN -> column + " in (:" + bindCollectionValue(value, params, counter, ValueType.CONDITION) + ")";
            case NOT_IN -> column + " not in (:" + bindCollectionValue(value, params, counter, ValueType.CONDITION) + ")";
            case GT, GTE, LT, LTE ->
                    throw new BadRequestException("Operation %s not supported for CONDITION".formatted(op));
        };
    }

    private String buildSpecValuePredicate(
            String column,
            FilterOperation op,
            FilterNodeValue value,
            Map<String, Object> params,
            AtomicInteger counter
    ) {
        return switch (value) {
            case FilterNodeValue.NumericValue ignored ->
                    buildNumericSpecPredicate(column, op, value, params, counter);
            case FilterNodeValue.StringValue ignored ->
                    buildStringValuePredicate(column, op, value, params, counter);
            case FilterNodeValue.StringListValue ignored ->
                    buildStringValuePredicate(column, op, value, params, counter);
            case FilterNodeValue.NoValue ignored -> switch (op) {
                case EXISTS -> column + " is not null";
                case NOT_EXISTS -> column + " is null";
                default -> throw new BadRequestException("NoValue only supports EXIST / NOT_EXISTS");
            };
            case FilterNodeValue.DateValue ignored ->
                    throw new BadRequestException("DateValue not supported for spec filters");
            case FilterNodeValue.ModelConditionValue ignored ->
                    throw new BadRequestException("ModelConditionValue not supported for spec filters");
        };
    }

    private String buildNumericSpecPredicate(
            String column,
            FilterOperation op,
            FilterNodeValue value,
            Map<String, Object> params,
            AtomicInteger counter
    ) {
        String casted = "cast(" + column + " as decimal(38,10))";

        return switch (op) {
            case EQ -> casted + " = :" + bindSingleValue(value, params, counter, ValueType.NUMERIC);
            case NE -> casted + " <> :" + bindSingleValue(value, params, counter, ValueType.NUMERIC);
            case GT -> casted + " > :" + bindSingleValue(value, params, counter, ValueType.NUMERIC);
            case GTE -> casted + " >= :" + bindSingleValue(value, params, counter, ValueType.NUMERIC);
            case LT -> casted + " < :" + bindSingleValue(value, params, counter, ValueType.NUMERIC);
            case LTE -> casted + " <= :" + bindSingleValue(value, params, counter, ValueType.NUMERIC);
            case IN -> casted + " in (:" + bindCollectionValue(value, params, counter, ValueType.NUMERIC) + ")";
            case NOT_IN -> casted + " not in (:" + bindCollectionValue(value, params, counter, ValueType.NUMERIC) + ")";
            case EXISTS -> casted + " is not null";
            case NOT_EXISTS -> casted + " is null";
        };
    }

    private String buildStringValuePredicate(
            String column,
            FilterOperation op,
            FilterNodeValue value,
            Map<String, Object> params,
            AtomicInteger counter
    ) {
        return switch (op) {
            case EQ -> column + " = :" + bindSingleValue(value, params, counter, ValueType.STRING);
            case NE -> column + " <> :" + bindSingleValue(value, params, counter, ValueType.STRING);
            case IN -> column + " in (:" + bindCollectionValue(value, params, counter, ValueType.STRING) + ")";
            case NOT_IN -> column + " not in (:" + bindCollectionValue(value, params, counter, ValueType.STRING) + ")";
            case EXISTS -> column + " is not null";
            case NOT_EXISTS -> column + " is null";
            case GT, GTE, LT, LTE ->
                    throw new BadRequestException("Operation %s not supported for string comparison".formatted(op));
        };
    }

    private String bindSingleValue(
            FilterNodeValue value,
            Map<String, Object> params,
            AtomicInteger counter,
            ValueType expectedType
    ) {
        int idx = counter.incrementAndGet();
        String name = "p" + idx;
        params.put(name, extractSingleValue(value, expectedType));
        return name;
    }

    private String bindCollectionValue(
            FilterNodeValue value,
            Map<String, Object> params,
            AtomicInteger counter,
            ValueType expectedType
    ) {
        int idx = counter.incrementAndGet();
        String name = "p" + idx;
        params.put(name, extractCollectionValue(value, expectedType));
        return name;
    }

    private Object extractSingleValue(FilterNodeValue value, ValueType expectedType) {
        return switch (expectedType) {
            case STRING -> switch (value) {
                case FilterNodeValue.StringValue v -> v.value();
                default -> throw new BadRequestException("Expected StringValue");
            };
            case NUMERIC -> switch (value) {
                case FilterNodeValue.NumericValue v -> v.value();
                default -> throw new BadRequestException("Expected NumericValue");
            };
            case DATE -> switch (value) {
                case FilterNodeValue.DateValue v -> java.sql.Date.valueOf(v.value());
                default -> throw new BadRequestException("Expected DateValue");
            };
            case CONDITION -> switch (value) {
                case FilterNodeValue.ModelConditionValue v -> v.value().name();
                default -> throw new BadRequestException("Expected ModelConditionValue");
            };
        };
    }

    private Object extractCollectionValue(FilterNodeValue value, ValueType expectedType) {
        return switch (expectedType) {
            case STRING -> switch (value) {
                case FilterNodeValue.StringListValue v -> v.values();
                default -> throw new BadRequestException("Expected StringListValue");
            };
            case NUMERIC -> switch (value) {
                case FilterNodeValue.StringListValue v -> v.values().stream().map(BigDecimal::new).toList();
                default -> throw new BadRequestException("Expected StringListValue for numeric collection");
            };
            case DATE -> switch (value) {
                case FilterNodeValue.StringListValue v -> v.values().stream()
                        .map(LocalDate::parse)
                        .map(java.sql.Date::valueOf)
                        .toList();
                default -> throw new BadRequestException("Expected StringListValue for date collection");
            };
            case CONDITION -> switch (value) {
                case FilterNodeValue.StringListValue v -> v.values();
                default -> throw new BadRequestException("Expected StringListValue for condition collection");
            };
        };
    }

    public record FilterSqlParts(
            String sql,
            Map<String, Object> parameters
    ) {
    }

    private enum ValueType {
        STRING,
        NUMERIC,
        DATE,
        CONDITION
    }
}