package com.lan.gestioncobros.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.FieldError;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import com.lan.gestioncobros.dto.ApiError;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 400 Bad Request JSON errors
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleJsonError(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        ex.printStackTrace();
        
        Throwable cause = ex.getCause();

        if (cause instanceof UnrecognizedPropertyException unrecognizedEx) {

            ApiError error = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "INVALID_FIELD",
                "JSON contains unknown fields",
                request.getRequestURI()
            );

            error.setErrors(List.of(
                Map.of(
                    "field", unrecognizedEx.getPropertyName(),
                    "message", "Field is not recognized"
                )
            )); 
            
            return ResponseEntity.badRequest().body(error);
        }

        if (cause instanceof InvalidFormatException formatEx) {

            String fieldName = formatEx.getPath()
                    .stream()
                    .map(ref -> ref.getFieldName())
                    .reduce((first, second) -> second)
                    .orElse("unknown");

            String message = String.format(
                    "Invalid value '%s', expected type: %s",
                    formatEx.getValue(),
                    formatEx.getTargetType().getSimpleName()
            );

            ApiError error = new ApiError(
                    HttpStatus.BAD_REQUEST.value(),
                    "INVALID_FORMAT",
                    "Invalid field format",
                    request.getRequestURI()
            );

            error.setErrors(List.of(
                Map.of(
                    "field", fieldName,
                    "message", message
                )
            ));

            return ResponseEntity.badRequest().body(error);
        }

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "INVALID_JSON",
                "Malformed JSON request",
                request
        );
    }

    // 400 Bad Request validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationError(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        ex.printStackTrace();

        List<Map<String, String>> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> Map.of(
                        "field", fieldError.getField(),
                        "message", fieldError.getDefaultMessage()
                ))
                .toList();

        ApiError error = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "VALIDATION_ERROR",
                "Validation failed",
                request.getRequestURI()
        );

        error.setErrors(errors);

        return ResponseEntity.badRequest().body(error);
    }

    // 400 Bad Request DB integrity
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        ex.printStackTrace();

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "DATA_INTEGRITY_ERROR",
                getRootMessage(ex),
                request
        );
    }

    // 401 UNAUTHORIZED
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiError> handleUnauthorized(
            UnauthorizedException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                "UNAUTHORIZED",
                ex.getMessage(),
                request
        );
    }

    // 404 Not Found endpoint
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiError> handleEndpointNotFound(
            NoHandlerFoundException ex,
            HttpServletRequest request) {

        ex.printStackTrace();

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "ENDPOINT_NOT_FOUND",
                "Endpoint does not exist",
                request
        );
    }

    // 404 Not Found business
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(
            NotFoundException ex,
            HttpServletRequest request) {

        ex.printStackTrace();

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "NOT_FOUND",
                ex.getMessage(),
                request
        );
    }

    // 409 Conflict
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> handleInvalidState(
            IllegalStateException ex,
            HttpServletRequest request) {

        ex.printStackTrace();

        return buildResponse(
                HttpStatus.CONFLICT,
                "INVALID_STATE",
                ex.getMessage(),
                request
        );
    }

    // 422 Unprocessable Content business rules
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusinessError(
            BusinessException ex,
            HttpServletRequest request) {

        ex.printStackTrace();

        return buildResponse(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "BUSINESS_RULE_VIOLATION",
                ex.getMessage(),
                request
        );
    }

    // 500 Internal Server Error SQL
    @ExceptionHandler(SQLException.class)
    public ResponseEntity<ApiError> handleSqlError(
            SQLException ex,
            HttpServletRequest request) {

        ex.printStackTrace();

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "SQL_ERROR",
                getRootMessage(ex),
                request
        );
    }

    // 500 Internal Server Error fallback
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericError(
            Exception ex,
            HttpServletRequest request) {

        ex.printStackTrace();

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR",
                "Unexpected error occurred",
                request
        );
    }

    private ResponseEntity<ApiError> buildResponse(
            HttpStatus status,
            String code,
            String detail,
            HttpServletRequest request) {

        ApiError error = new ApiError(
                status.value(),
                code,
                detail,
                request.getRequestURI()
        );

        return ResponseEntity.status(status).body(error);
    }

    private Throwable getRootCause(Throwable ex) {
        while (ex.getCause() != null) {
            ex = ex.getCause();
        }
        return ex;
    }

    private String getRootMessage(Throwable ex) {
        Throwable root = getRootCause(ex);
        return root.getMessage() != null ? root.getMessage() : "";
    }
}