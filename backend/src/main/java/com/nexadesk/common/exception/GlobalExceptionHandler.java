package com.nexadesk.common.exception;

import com.nexadesk.common.response.ApiError;
import jakarta.servlet.http.HttpServletRequest;

import java.time.Instant;
import java.util.Map;
import java.util.LinkedHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice(basePackages = "com.nexadesk")
public class GlobalExceptionHandler {

    private static final Logger log =
        LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ApiError> response(
            HttpStatusCode status,
            String message,
            HttpServletRequest request,
            Map<String, String> fieldErrors) {

        HttpStatus knownStatus =
            HttpStatus.resolve(status.value());

        ApiError error = new ApiError(
            Instant.now().toString(),
            status.value(),
            knownStatus == null
                ? "HTTP_ERROR"
                : knownStatus.name(),
            message,
            request.getRequestURI(),
            fieldErrors
        );

        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        return response(
            HttpStatus.NOT_FOUND,
            ex.getMessage(),
            request,
            Map.of()
        );
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> badRequest(
            BadRequestException ex,
            HttpServletRequest request) {

        return response(
            HttpStatus.BAD_REQUEST,
            ex.getMessage(),
            request,
            Map.of()
        );
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiError> conflict(
            DuplicateResourceException ex,
            HttpServletRequest request) {

        return response(
            HttpStatus.CONFLICT,
            ex.getMessage(),
            request,
            Map.of()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> errors =
            new LinkedHashMap<>();

        ex.getBindingResult()
            .getFieldErrors()
            .forEach(error -> errors.putIfAbsent(
                error.getField(),
                error.getDefaultMessage()
            ));

        return response(
            HttpStatus.BAD_REQUEST,
            "Validation failed",
            request,
            errors
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> invalidJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return response(
            HttpStatus.BAD_REQUEST,
            "Invalid request body",
            request,
            Map.of()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(
            Exception ex,
            HttpServletRequest request) {

        if (ex instanceof ErrorResponse frameworkError) {

            HttpStatusCode status =
                frameworkError.getStatusCode();

            ResponseEntity<ApiError> result = response(
                status,
                status.is5xxServerError()
                    ? "Internal server error"
                    : "Request could not be processed",
                request,
                Map.of()
            );

            return ResponseEntity.status(status)
                .headers(frameworkError.getHeaders())
                .body(result.getBody());
        }

        log.error(
            "Unexpected error at {}",
            request.getRequestURI(),
            ex
        );

        return response(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Something went wrong. Please try again later.",
            request,
            Map.of()
        );
    }
}