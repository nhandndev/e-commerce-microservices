package com.example.shopcore.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
@Getter
public enum ErrorCode {
    // HTTP and validation
    BAD_REQUEST("ERR-0400", HttpStatus.BAD_REQUEST, "The request is invalid."),
    UNAUTHORIZED("ERR-0401", HttpStatus.UNAUTHORIZED, "Authentication is required."),
    FORBIDDEN("ERR-0403", HttpStatus.FORBIDDEN, "You do not have permission to perform this action."),
    NOT_FOUND("ERR-0404", HttpStatus.NOT_FOUND, "The requested resource was not found."),
    METHOD_NOT_ALLOWED("ERR-0405", HttpStatus.METHOD_NOT_ALLOWED, "This HTTP method is not supported for the requested resource."),
    NOT_ACCEPTABLE("ERR-0406", HttpStatus.NOT_ACCEPTABLE, "The requested response format is not supported."),
    CONFLICT("ERR-0409", HttpStatus.CONFLICT, "The request conflicts with the current state of the resource."),
    PAYLOAD_TOO_LARGE("ERR-0413", HttpStatus.PAYLOAD_TOO_LARGE, "The request body exceeds the size limit."),
    UNSUPPORTED_MEDIA_TYPE("ERR-0415", HttpStatus.UNSUPPORTED_MEDIA_TYPE, "The request content type is not supported."),
    UNPROCESSABLE_ENTITY("ERR-0422", HttpStatus.UNPROCESSABLE_ENTITY, "The request data could not be processed."),
    VALIDATION_FAILED("ERR-0422-V", HttpStatus.BAD_REQUEST, "One or more request fields are invalid."),
    TOO_MANY_REQUESTS("ERR-0429", HttpStatus.TOO_MANY_REQUESTS, "You have sent too many requests. Try again later."),
    INTERNAL_SERVER_ERROR("ERR-0500", HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred."),
    SERVICE_UNAVAILABLE("ERR-0503", HttpStatus.SERVICE_UNAVAILABLE, "The service is temporarily unavailable."),
    GATEWAY_TIMEOUT("ERR-0504", HttpStatus.GATEWAY_TIMEOUT, "A dependent service did not respond in time."),
    ACCESS_DENIED("ERR-0403-A", HttpStatus.FORBIDDEN, "Access was denied."),

    // Auth
    AUTH_TOKEN_INVALID("AUTH-1001", HttpStatus.UNAUTHORIZED, "The token is invalid."),
    AUTH_TOKEN_EXPIRED("AUTH-1002", HttpStatus.UNAUTHORIZED, "The token has expired."),
    AUTH_USERNAME_EXISTS("AUTH-1003", HttpStatus.CONFLICT, "This username is already in use."),
    AUTH_EMAIL_EXISTS("AUTH-1004", HttpStatus.CONFLICT, "This email address is already in use."),
    AUTH_PHONE_EXISTS("AUTH-1005", HttpStatus.CONFLICT, "This phone number is already in use."),
    AUTH_USER_NOT_FOUND("AUTH-1006", HttpStatus.NOT_FOUND, "The user was not found."),
    AUTH_ROLE_NOT_FOUND("AUTH-1007", HttpStatus.NOT_FOUND, "The role was not found."),
    AUTH_PASSWORD_MANAGED_BY_KEYCLOAK(
            "AUTH-1008", HttpStatus.BAD_REQUEST, "Change your password through the identity provider."),
    AUTH_INVALID_CREDENTIALS("AUTH-1009", HttpStatus.UNAUTHORIZED, "The login credentials are invalid."),
    AUTH_INACTIVE("AUTH-1010", HttpStatus.FORBIDDEN, "The Account Is Inactive."),

    // Catalog
    PRODUCT_NOT_FOUND("PRD-2001", HttpStatus.NOT_FOUND, "The product was not found."),
    PRODUCT_NAME_EXISTS("PRD-2002", HttpStatus.CONFLICT, "This product name is already in use."),
    CATEGORY_NOT_FOUND("PRD-2003", HttpStatus.NOT_FOUND, "The category was not found."),

    // Inventory
    WAREHOUSE_NOT_FOUND("INV-3001", HttpStatus.NOT_FOUND, "The warehouse was not found."),
    STOCK_INSUFFICIENT("INV-3002", HttpStatus.CONFLICT, "There is not enough stock for the requested quantity."),

    // Order and cart
    ORDER_NOT_FOUND("ORD-4001", HttpStatus.NOT_FOUND, "The order was not found."),
    CART_NOT_FOUND("ORD-4002", HttpStatus.NOT_FOUND, "The cart was not found."),
    ORDER_NOT_CANCELLABLE("ORD-4003", HttpStatus.CONFLICT, "The order cannot be cancelled in its current status."),
    CART_CHANGED("CART_CHANGED", HttpStatus.CONFLICT, "Your cart has changed. Review it before checking out."),
    EMPTY_CART("EMPTY_CART", HttpStatus.CONFLICT, "Your cart is empty."),
    IDEMPOTENCY_CONFLICT(
            "IDEMPOTENCY_CONFLICT", HttpStatus.CONFLICT, "This idempotency key was already used for a different request."),

    // Payment
    PAYMENT_FAILED("PAY-5001", HttpStatus.BAD_REQUEST, "The payment could not be completed."),
    PAYMENT_NOT_FOUND("PAY-5002", HttpStatus.NOT_FOUND, "The payment was not found.");

    private final String code;
    private final HttpStatus httpStatus;
    private final String message;
}
