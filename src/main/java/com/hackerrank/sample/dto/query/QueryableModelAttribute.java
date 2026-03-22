package com.hackerrank.sample.dto.query;

import com.hackerrank.sample.dto.query.filter.FilterNodeValue;
import com.hackerrank.sample.dto.query.filter.FilterOperation;
import com.hackerrank.sample.dto.query.rank.RankingOperation;

import java.util.EnumSet;

import java.util.Set;

public enum QueryableModelAttribute {
    PRICE(
            FilterNodeValue.NumericValue.class,
            EnumSet.of(FilterOperation.GTE, FilterOperation.LTE, FilterOperation.GT, FilterOperation.LT),
            EnumSet.of(RankingOperation.PREFER_HIGHER, RankingOperation.PREFER_LOWER)
    ),
    RATING(
            FilterNodeValue.NumericValue.class,
            EnumSet.of(FilterOperation.GTE, FilterOperation.LTE, FilterOperation.GT, FilterOperation.LT),
            EnumSet.of(RankingOperation.PREFER_HIGHER, RankingOperation.PREFER_LOWER)
    ),
    RELEASE_DATE(
            FilterNodeValue.DateValue.class,
            EnumSet.of(FilterOperation.GTE, FilterOperation.LTE, FilterOperation.GT, FilterOperation.LT),
            EnumSet.of(RankingOperation.PREFER_HIGHER, RankingOperation.PREFER_LOWER)
    ),
    CONDITION(
            FilterNodeValue.ModelConditionValue.class,
            EnumSet.of(FilterOperation.EQ, FilterOperation.NE),
            EnumSet.of(RankingOperation.PREFER_EQUALS)
    ),
    SHIPPING_DAYS(
            FilterNodeValue.NumericValue.class,
            EnumSet.of(FilterOperation.GTE, FilterOperation.LTE, FilterOperation.GT, FilterOperation.LT),
            EnumSet.of(RankingOperation.PREFER_HIGHER, RankingOperation.PREFER_LOWER)
    ),
    BRAND(
            FilterNodeValue.StringValue.class,
            EnumSet.of(FilterOperation.IN, FilterOperation.NOT_IN, FilterOperation.EQ, FilterOperation.NE),
            EnumSet.of(RankingOperation.PREFER_EQUALS)
    );

    private final Class<? extends FilterNodeValue> valueType;
    private final Set<FilterOperation> supportedFilterOps;
    private final Set<RankingOperation> supportedRankingOps;

    QueryableModelAttribute(
            Class<? extends FilterNodeValue> valueType,
            Set<FilterOperation> supportedFilterOps,
            Set<RankingOperation> supportedRankingOps
    ) {
        this.valueType = valueType;
        this.supportedFilterOps = supportedFilterOps;
        this.supportedRankingOps = supportedRankingOps;
    }

    public Class<? extends FilterNodeValue> valueType() {
        return valueType;
    }

    public boolean supportsOperation(FilterOperation op) {
        return supportedFilterOps.contains(op);
    }

    public boolean supportsOperation(RankingOperation op) {
        return supportedRankingOps.contains(op);
    }
}