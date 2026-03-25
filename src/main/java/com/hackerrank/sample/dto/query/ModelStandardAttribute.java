package com.hackerrank.sample.dto.query;

import lombok.Getter;

@Getter
public enum ModelStandardAttribute {
    PRICE(true),
    RATING(true),
    RELEASE_DATE(true),
    CONDITION(true),
    SHORT_DESCRIPTION(false),
    LONG_DESCRIPTION(false),
    BRAND(false),
    ;

    private final boolean comparable;
    ModelStandardAttribute(boolean comparable){
        this.comparable = comparable;
    }
}