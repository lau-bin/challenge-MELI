package com.hackerrank.sample.dto.query.filter;

import com.hackerrank.sample.dto.query.rank.RankingOperation;

import java.util.Set;
import java.util.function.Function;

public enum FilterOperation {
    EQ(v -> v instanceof FilterNodeValue.NumericValue
            || v instanceof FilterNodeValue.StringValue
            || v instanceof FilterNodeValue.DateValue
            || v instanceof FilterNodeValue.ModelConditionValue),

    NE(v -> v instanceof FilterNodeValue.NumericValue
            || v instanceof FilterNodeValue.StringValue
            || v instanceof FilterNodeValue.DateValue
            || v instanceof FilterNodeValue.ModelConditionValue),

    GT(v -> v instanceof FilterNodeValue.NumericValue
            || v instanceof FilterNodeValue.DateValue),

    GTE(v -> v instanceof FilterNodeValue.NumericValue
            || v instanceof FilterNodeValue.DateValue),

    LT(v -> v instanceof FilterNodeValue.NumericValue
            || v instanceof FilterNodeValue.DateValue),

    LTE(v -> v instanceof FilterNodeValue.NumericValue
            || v instanceof FilterNodeValue.DateValue),

    IN(v -> v instanceof FilterNodeValue.StringListValue),
    NOT_IN(v -> v instanceof FilterNodeValue.StringListValue),
    EXISTS(v -> v instanceof FilterNodeValue.NoValue),
    NOT_EXISTS(v -> v instanceof FilterNodeValue.NoValue);

    private final java.util.function.Predicate<FilterNodeValue> supportsValue;

    FilterOperation(java.util.function.Predicate<FilterNodeValue> supportsValue) {
        this.supportsValue = supportsValue;
    }

    public boolean supportsValue(FilterNodeValue value) {
        return supportsValue.test(value);
    }
}
