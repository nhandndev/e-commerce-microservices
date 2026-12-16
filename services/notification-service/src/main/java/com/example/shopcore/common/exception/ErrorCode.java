package com.example.shopcore.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    BAD_REQUEST("ERR-0400", HttpStatus.BAD_REQUEST, "The request is invalid."),
    UNAUTHORIZED("ERR-0401", HttpStatus.UNAUTHORIZED, "Authentication is required."),
    FORBIDDEN("ERR-0403", HttpStatus.FORBIDDEN, "You do not have permission to perform this action."),
    NOT_FOUND("ERR-0404", HttpStatus.NOT_FOUND, "The requested resource was not found."),
    VALIDATION_FAILED("ERR-0422-V", HttpStatus.BAD_REQUEST, "One or more request fields are invalid."),
    INTERNAL_SERVER_ERROR("ERR-0500", HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred."),
    NOTIFICATION_NOT_FOUND("NOTIF-6001", HttpStatus.NOT_FOUND, "The notification was not found."),
    NOTIFICATION_TYPE_INVALID("NOTIF-6002", HttpStatus.BAD_REQUEST, "The notification type is invalid.");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
