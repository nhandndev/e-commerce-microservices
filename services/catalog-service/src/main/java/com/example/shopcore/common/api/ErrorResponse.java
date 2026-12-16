package com.example.shopcore.common.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ErrorResponse {
    private final String type;
    private final String title;
    private final int status;
    private final String detail;
    private final String instance;
    private final String code;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private final List<FieldViolation> errors;

    public record FieldViolation(String field, String message) {
    }
}
