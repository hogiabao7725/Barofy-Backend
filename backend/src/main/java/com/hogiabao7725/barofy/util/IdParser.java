package com.hogiabao7725.barofy.util;

import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;

import java.util.UUID;

public final class IdParser {

    private IdParser() {

    }

    /**
     * Parses a raw string into a UUID.
     * Throws an AppException with the provided ErrorCode if the rawId is null, blank, or invalid.
     *
     * @param rawId the string representation of the UUID
     * @param errorCode the specific error code to throw on failure
     * @return the parsed UUID
     */
    public static UUID parseUuid(String rawId, ErrorCode errorCode) {
        if (rawId == null || rawId.isBlank()) {
            throw new AppException(errorCode);
        }

        try {
            return UUID.fromString(rawId.trim());
        } catch (IllegalArgumentException e) {
            throw new AppException(errorCode);
        }
    }
}
