package com.technonext.map_service.model.dto.response.base;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RateLimit {
    private int limit;          // Maximum number of requests allowed
    private int remaining;      // Number of requests remaining in the current window
    private Instant reset;      // When the rate limit window resets
    private String retryAfter;  // Optional: Time to wait before retrying if limit exceeded

    // Helper method to create rate limit info
    public static RateLimit create(int limit, int remaining, Instant reset) {
        return RateLimit.builder()
            .limit(limit)
            .remaining(remaining)
            .reset(reset)
            .build();
    }

    // Helper method for when rate limit is exceeded
    public static RateLimit exceeded(int limit, Instant reset, String retryAfter) {
        return RateLimit.builder()
            .limit(limit)
            .remaining(0)
            .reset(reset)
            .retryAfter(retryAfter)
            .build();
    }
}
