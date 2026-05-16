package com.spareparts.auth.web.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiError(Instant timestamp, String path, String code, String message, Map<String, String> details) {

    public static ApiError of(String path, String code, String message) {
        return new ApiError(Instant.now(), path, code, message, null);
    }

    public static ApiError of(String path, String code, String message, Map<String, String> details) {
        return new ApiError(Instant.now(), path, code, message, details);
    }
}
