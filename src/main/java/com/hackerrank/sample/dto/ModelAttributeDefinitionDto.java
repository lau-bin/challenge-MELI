package com.hackerrank.sample.dto;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 *
 * @param id entity id
 * @param code search code
 * @param name display name TODO localization pending
 * @param unit measurement unit
 * @param comparable true if this attribute can have a value
 * @implNote TODO implement endpoint to add attributes / implement endpoint to query attribute definitions
 */
@NullMarked
public record ModelAttributeDefinitionDto(
        @Nullable Long id,
        String code,
        String name,
        @Nullable String unit,
        Boolean comparable
) {
}
