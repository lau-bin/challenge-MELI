package com.hackerrank.sample.dto.query.filter;

import com.hackerrank.sample.dto.query.ModelCondition;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public sealed interface FilterNodeValue
        permits FilterNodeValue.NoValue, FilterNodeValue.StringValue, FilterNodeValue.NumericValue, FilterNodeValue.DateValue,
        FilterNodeValue.StringListValue, FilterNodeValue.ModelConditionValue {
    record NoValue() implements FilterNodeValue {
        public static final NoValue INSTANCE = new NoValue();
    }

    record StringValue(String value) implements FilterNodeValue {
    }

    record NumericValue(BigDecimal value) implements FilterNodeValue {
    }

    record DateValue(LocalDate value) implements FilterNodeValue {
    }

    record StringListValue(List<String> values) implements FilterNodeValue {
    }

    record ModelConditionValue(ModelCondition value) implements FilterNodeValue {
    }
}
