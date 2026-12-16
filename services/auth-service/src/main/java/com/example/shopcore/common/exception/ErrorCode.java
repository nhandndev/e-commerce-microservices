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
    AUTH_TOKEN_INVALID("AUTH-1001", HttpStatus.UNAUTHORIZED, "The token is invalid."),
    AUTH_TOKEN_EXPIRED("AUTH-1002", HttpStatus.UNAUTHORIZED, "The token has expired."),
    AUTH_USERNAME_EXISTS("AUTH-1003", HttpStatus.CONFLICT, "This username is already in use."),
    AUTH_EMAIL_EXISTS("AUTH-1004", HttpStatus.CONFLICT, "This email address is already in use."),
    AUTH_ROLE_NOT_FOUND("AUTH-1007", HttpStatus.NOT_FOUND, "The role was not found."),
    AUTH_INVALID_CREDENTIALS("AUTH-1009", HttpStatus.UNAUTHORIZED, "The login credentials are invalid."),
    AUTH_INACTIVE("AUTH-1010", HttpStatus.FORBIDDEN, "The account is inactive."),
    SERVICE_CLIENT_NOT_FOUND("AUTH-1101", HttpStatus.UNAUTHORIZED, "The service client was not found."),
    SERVICE_CLIENT_SECRET_INVALID("AUTH-1102", HttpStatus.UNAUTHORIZED, "The service client secret is invalid."),
    SERVICE_CLIENT_INACTIVE("AUTH-1103", HttpStatus.UNAUTHORIZED, "The service client is inactive."),
    SERVICE_GRANT_TYPE_INVALID("AUTH-1104", HttpStatus.BAD_REQUEST, "The grant type is invalid."),
    SERVICE_SCOPE_NOT_ALLOWED("AUTH-1105", HttpStatus.FORBIDDEN, "The requested service scope is not allowed.");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
