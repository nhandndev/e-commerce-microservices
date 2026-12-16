package com.example.shopcore.common.exception;

import java.util.List;
import java.util.Objects;

import com.example.shopcore.common.api.ErrorResponse;
import com.example.shopcore.common.api.ErrorResponse.FieldViolation;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<Object> handleAppException(AppException exception, WebRequest request) {
        return respond(exception, exception.getErrorCode(), HttpHeaders.EMPTY, request, List.of());
    }

    @Override
    public ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request
    ) {
        List<FieldViolation> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldViolation(error.getField(),
                        Objects.requireNonNullElse(error.getDefaultMessage(), "Invalid value.")))
                .toList();
        return respond(exception, ErrorCode.VALIDATION_FAILED, headers, request, errors);
    }

    @Override
    public ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request
    ) {
        return respond(exception, ErrorCode.BAD_REQUEST, headers, request, List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpectedException(Exception exception, WebRequest request) {
        // The original database error may be wrapped in another exception.
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            // Another request already updated this record.
            if (cause instanceof OptimisticLockingFailureException) {
                return respond(exception, ErrorCode.CONFLICT, HttpHeaders.EMPTY, request, List.of());
            }
            // The category name or product SKU is already in use.
            if (cause instanceof ConstraintViolationException violation
                    && ("uk_categories_normalized_name".equals(violation.getConstraintName())
                            || "uk_products_sku".equals(violation.getConstraintName()))) {
                return respond(exception, ErrorCode.CONFLICT, HttpHeaders.EMPTY, request, List.of());
            }
        }
        log.error("Unexpected error while handling a request.", exception);
        return respond(exception, ErrorCode.INTERNAL_SERVER_ERROR, HttpHeaders.EMPTY, request, List.of());
    }

    private ResponseEntity<Object> respond(
            Exception exception, ErrorCode errorCode, HttpHeaders headers, WebRequest request,
            List<FieldViolation> errors
    ) {
        String instance = null;
        if (request instanceof ServletWebRequest servletRequest) {
            instance = servletRequest.getRequest().getRequestURI();
        }

        var status = errorCode.getHttpStatus();
        ErrorResponse body = ErrorResponse.builder()
                .type("about:blank")
                .title(status.getReasonPhrase())
                .status(status.value())
                .detail(errorCode.getMessage())
                .instance(instance)
                .code(errorCode.getCode())
                .errors(errors)
                .build();

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.putAll(headers);
        responseHeaders.setContentType(MediaType.APPLICATION_PROBLEM_JSON);
        return handleExceptionInternal(exception, body, responseHeaders, status, request);
    }
}
