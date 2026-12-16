package com.example.shopcore.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    BAD_REQUEST("ERR-0400", HttpStatus.BAD_REQUEST, "The request is invalid.");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
