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
    CONFLICT("ERR-0409", HttpStatus.CONFLICT, "The request conflicts with the current state of the resource."),
    VALIDATION_FAILED("ERR-0422-V", HttpStatus.BAD_REQUEST, "One or more request fields are invalid."),
    INTERNAL_SERVER_ERROR("ERR-0500", HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred."),
    PRODUCT_NOT_FOUND("PRD-2001", HttpStatus.NOT_FOUND, "The product was not found."),
    PRODUCT_NAME_EXISTS("PRD-2002", HttpStatus.CONFLICT, "This product name is already in use."),
    CATEGORY_NOT_FOUND("PRD-2003", HttpStatus.NOT_FOUND, "The category was not found.");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
