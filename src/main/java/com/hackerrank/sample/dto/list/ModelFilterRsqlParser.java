package com.hackerrank.sample.dto.list;

import com.hackerrank.sample.dto.query.QueryableModelAttribute;
import com.hackerrank.sample.model.ModelCondition;
import com.hackerrank.sample.dto.query.filter.FilterNode;
import com.hackerrank.sample.dto.query.filter.FilterNodeValue;
import com.hackerrank.sample.dto.query.filter.FilterOperation;
import com.hackerrank.sample.dto.query.filter.LogicalOperator;
import cz.jirutka.rsql.parser.RSQLParser;
import cz.jirutka.rsql.parser.ast.AndNode;
import cz.jirutka.rsql.parser.ast.ComparisonNode;
import cz.jirutka.rsql.parser.ast.ComparisonOperator;
import cz.jirutka.rsql.parser.ast.LogicalNode;
import cz.jirutka.rsql.parser.ast.Node;
import cz.jirutka.rsql.parser.ast.OrNode;
import cz.jirutka.rsql.parser.ast.RSQLVisitor;
import cz.jirutka.rsql.parser.ast.RSQLOperators;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Component
public final class ModelFilterRsqlParser {

    private static final String ATTRIBUTE_PREFIX = "attr.";
    private static final String SPEC_PREFIX = "spec.";

    private static final ComparisonOperator EXISTS = new ComparisonOperator("=exists=", false);
    private static final ComparisonOperator NOT_EXISTS = new ComparisonOperator("=notexists=", false);

    private final RSQLParser parser;

    public ModelFilterRsqlParser() {
        Set<ComparisonOperator> operators = new HashSet<>(RSQLOperators.defaultOperators());
        operators.add(EXISTS);
        operators.add(NOT_EXISTS);
        this.parser = new RSQLParser(operators);
    }

    public FilterNode parse(String rsql) {
        if (rsql == null || rsql.isBlank()) {
            throw new IllegalArgumentException("filter must not be blank");
        }

        Node root = parser.parse(rsql);
        return root.accept(new FilterBuildingVisitor());
    }

    private static final class FilterBuildingVisitor implements RSQLVisitor<FilterNode, Void> {

        @Override
        public FilterNode visit(AndNode node, Void param) {
            return new FilterNode.FilterGroup(LogicalOperator.AND, visitChildren(node));
        }

        @Override
        public FilterNode visit(OrNode node, Void param) {
            return new FilterNode.FilterGroup(LogicalOperator.OR, visitChildren(node));
        }

        @Override
        public FilterNode visit(ComparisonNode node, Void param) {
            String selector = node.getSelector();
            FilterOperation op = toFilterOperation(node.getOperator());
            List<String> args = normalizeArguments(node.getArguments());
            FilterNode filterNode;
            if (selector.startsWith(ATTRIBUTE_PREFIX)) {
                QueryableModelAttribute attribute = parseAttribute(selector.substring(ATTRIBUTE_PREFIX.length()));
                filterNode = validateAttributeFilterNode(buildAttributeFilterNode(attribute, op, args));
            } else if (selector.startsWith(SPEC_PREFIX)) {
                String specPath = selector.substring(SPEC_PREFIX.length());
                filterNode = validateSpecFilterNode(buildSpecFilterNode(specPath, op, args));
            } else {
                throw new IllegalArgumentException("Unknown selector prefix: " + selector);
            }
            return filterNode;
        }

        private List<FilterNode> visitChildren(LogicalNode node) {
            List<FilterNode> out = new ArrayList<>(node.getChildren().size());
            for (Node child : node.getChildren()) {
                out.add(child.accept(this));
            }
            return out;
        }
    }

    private static FilterNode.AttributeFilterNode validateAttributeFilterNode(FilterNode.AttributeFilterNode node) {
        if (!node.attribute().supportsOperation(node.op())) {
            throw new IllegalArgumentException(
                    "Attribute '%s' does not support operation '%s'"
                            .formatted(node.attribute(), node.op())
            );
        }

        if (!node.op().supportsValue(node.value())) {
            throw new IllegalArgumentException(
                    "Operation '%s' does not support value type '%s' for attribute '%s'"
                            .formatted(node.op(), node.value().getClass().getSimpleName(), node.attribute())
            );
        }
        return node;
    }

    private static FilterNode.SpecFilterNode validateSpecFilterNode(FilterNode.SpecFilterNode node) {
        if (!node.op().supportsValue(node.value())) {
            throw new IllegalArgumentException(
                    "Operation '%s' does not support value type '%s' for spec '%s'"
                            .formatted(node.op(), node.value().getClass().getSimpleName(), node.specPath())
            );
        }
        return node;
    }

    private static FilterNode.AttributeFilterNode buildAttributeFilterNode(
            QueryableModelAttribute attribute,
            FilterOperation op,
            List<String> args
    ) {
        if (attribute.valueType() == FilterNodeValue.NoValue.class) {
            if (!args.isEmpty()) {
                throw new IllegalArgumentException("Attribute '%s' requires no arguments, got %d".formatted(attribute, args.size()));
            }
            return new FilterNode.AttributeFilterNode(attribute, op, FilterNodeValue.NoValue.INSTANCE);
        }
        if (attribute.valueType() == FilterNodeValue.DateValue.class) {
            if (args.size() != 1) {
                throw new IllegalArgumentException("Attribute '%s' requires one argument, got %d".formatted(attribute, args.size()));
            }
            return new FilterNode.AttributeFilterNode(attribute, op, parseDateValue(args.getFirst(), attribute.name()));
        }
        if (attribute.valueType() == FilterNodeValue.NumericValue.class) {
            if (args.size() != 1) {
                throw new IllegalArgumentException("Attribute '%s' requires one argument, got %d".formatted(attribute, args.size()));
            }
            return new FilterNode.AttributeFilterNode(attribute, op, parseNumericValue(args.getFirst(), attribute.name()));
        }
        if (attribute.valueType() == FilterNodeValue.StringValue.class) {
            if (args.isEmpty()) {
                throw new IllegalArgumentException("Attribute '%s' requires at least one argument, got 0".formatted(attribute));
            }
            if (args.size() > 1){
                return new FilterNode.AttributeFilterNode(attribute, op, new FilterNodeValue.StringListValue(args));
            }
            return new FilterNode.AttributeFilterNode(attribute, op, new FilterNodeValue.StringValue(args.getFirst()));
        }
        if (attribute.valueType() == FilterNodeValue.ModelConditionValue.class) {
            if (args.size() != 1) {
                if (args.stream().anyMatch(String::isBlank)) {
                    throw new IllegalArgumentException("Blank elements are not allowed");
                }
                throw new IllegalArgumentException("Attribute '%s' requires one argument, got %d".formatted(attribute, args.size()));
            }
            return new FilterNode.AttributeFilterNode(attribute, op, parseConditionValue(args.getFirst(), attribute.name()));
        }
        throw new IllegalArgumentException("Attribute '%s' not implemented".formatted(attribute));
    }

    private static FilterNode.SpecFilterNode buildSpecFilterNode(
            String specPath,
            FilterOperation op,
            List<String> args
    ) {
        if (specPath == null || specPath.isBlank()) {
            throw new IllegalArgumentException("spec path must not be blank");
        }
        if (args.isEmpty()) {
            return new FilterNode.SpecFilterNode(specPath, op, FilterNodeValue.NoValue.INSTANCE);
        }
        if (args.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException("Blank elements are not allowed");
        }
        return switch (op) {
            case NOT_IN, IN -> new FilterNode.SpecFilterNode(specPath, op, new FilterNodeValue.StringListValue(args));
            default -> {
                if (args.size() > 1) {
                    throw new IllegalArgumentException("Operation '%s' requires exactly one argument, got %d".formatted(op, args.size()));
                }
                yield new FilterNode.SpecFilterNode(specPath, op, new FilterNodeValue.StringValue(args.getFirst()));
            }
        };
    }

    private static FilterNodeValue.NumericValue parseNumericValue(String raw, String selector) {
        try {
            return new FilterNodeValue.NumericValue(new BigDecimal(raw));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Invalid numeric value for '%s': '%s'".formatted(selector, raw),
                    ex
            );
        }
    }

    private static FilterNodeValue.DateValue parseDateValue(String raw, String selector) {
        try {
            return new FilterNodeValue.DateValue(LocalDate.parse(raw));
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Invalid ISO date value for '%s': '%s'".formatted(selector, raw),
                    ex
            );
        }
    }

    private static FilterNodeValue.ModelConditionValue parseConditionValue(String raw, String selector) {
        try {
            return new FilterNodeValue.ModelConditionValue(ModelCondition.valueOf(raw));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid condition value for '%s': '%s'".formatted(selector, raw),
                    ex
            );
        }
    }

    private static QueryableModelAttribute parseAttribute(String raw) {
        try {
            return QueryableModelAttribute.valueOf(raw);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown attribute: " + raw, ex);
        }
    }

    private static List<String> normalizeArguments(@Nullable List<String> arguments) {
        if (arguments == null || arguments.isEmpty()) {
            return List.of();
        }

        return arguments.stream()
                .map(String::trim)
                .toList();
    }

    private static FilterOperation toFilterOperation(ComparisonOperator op) {
        return switch (op.getSymbol()) {
            case "==" -> FilterOperation.EQ;
            case "!=" -> FilterOperation.NE;
            case "=lt=", "<" -> FilterOperation.LT;
            case "=le=", "<=" -> FilterOperation.LTE;
            case "=gt=", ">" -> FilterOperation.GT;
            case "=ge=", ">=" -> FilterOperation.GTE;
            case "=in=" -> FilterOperation.IN;
            case "=out=" -> FilterOperation.NOT_IN;
            case "=exists=" -> FilterOperation.EXISTS;
            case "=notexists=" -> FilterOperation.NOT_EXISTS;
            default -> throw new IllegalArgumentException("Unsupported operator: " + op.getSymbol());
        };
    }
}