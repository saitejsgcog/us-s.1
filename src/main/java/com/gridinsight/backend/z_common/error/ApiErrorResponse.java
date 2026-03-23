package com.gridinsight.backend.z_common.error;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

/**
 * Standard API v1 error payload returned by all endpoints.
 * Fields: code, message, correlationId, timestamp.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiErrorResponse {

    private String code;
    private String message;
    private String correlationId;
    private Instant timestamp;

    public ApiErrorResponse() {}

    private ApiErrorResponse(Builder builder) {
        this.code = builder.code;
        this.message = builder.message;
        this.correlationId = builder.correlationId;
        this.timestamp = builder.timestamp;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getCode() { return code; }
    public String getMessage() { return message; }
    public String getCorrelationId() { return correlationId; }
    public Instant getTimestamp() { return timestamp; }

    public void setCode(String code) { this.code = code; }
    public void setMessage(String message) { this.message = message; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public static class Builder {
        private String code;
        private String message;
        private String correlationId;
        private Instant timestamp;

        public Builder code(String code) { this.code = code; return this; }
        public Builder message(String message) { this.message = message; return this; }
        public Builder correlationId(String correlationId) { this.correlationId = correlationId; return this; }
        public Builder timestamp(Instant timestamp) { this.timestamp = timestamp; return this; }

        public ApiErrorResponse build() {
            return new ApiErrorResponse(this);
        }
    }
}
