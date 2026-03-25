package com.hackerrank.sample.infra;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Constants {
    @Getter
    private static final String ADMIN_ROLE = "ADMIN";
}
