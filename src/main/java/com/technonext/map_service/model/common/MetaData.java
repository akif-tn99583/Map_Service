package com.technonext.map_service.model.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MetaData {
    private String timestamp;
    private String traceId;
    private String apiVersion;
    private String requestId;
    private String environment;
    private String region;
    private String clientIp;
    private Long requestTime;
    private String correlationId;
    private RateLimit rateLimit;
}
