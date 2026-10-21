package com.hogiabao7725.barofy.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class StringNormalizer {

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.strip();
        return normalized.isEmpty() ? null : normalized;
    }

    public static String trimToLowerNull(String value) {
        String normalized = trimToNull(value);
        return normalized != null ? normalized.toLowerCase() : null;
    }
}
