package com.adi.ShreeBalaJiSettringHouseApp.exception;

import com.adi.ShreeBalaJiSettringHouseApp.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ApiResponse<ErrorResponse>> buildErrorResponse(HttpStatus status, String errorStr, String message, String path, Map<String, String> fieldErrors) {
        ErrorResponse error = new ErrorResponse(status.value(), errorStr, message, path);
        if (fieldErrors != null) {
            error.setFieldErrors(fieldErrors);
        }
        ApiResponse<ErrorResponse> response = new ApiResponse<>(false, message, error);
        return new ResponseEntity<>(response, status);
    }

    // 404 - resource (customer/product/invoice/user) not found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request.getRequestURI(), null);
    }

    // 409 - e.g. email already registered
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleDuplicateResource(DuplicateResourceException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), request.getRequestURI(), null);
    }

    // 400 - invalid role string sent during registration
    @ExceptionHandler(InvalidRoleException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleInvalidRole(InvalidRoleException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request.getRequestURI(), null);
    }

    // 400 - customer typed the wrong shop name during registration / public product view
    @ExceptionHandler(ShopNameMismatchException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleShopNameMismatch(ShopNameMismatchException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request.getRequestURI(), null);
    }

    // 409 - not enough patree/bally/chahali/phrma in stock to fulfil a request
    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleInsufficientStock(InsufficientStockException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), request.getRequestURI(), null);
    }

    // 400 - trying to deliver/reject a request that's already been actioned
    @ExceptionHandler(InvalidRequestStateException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleInvalidRequestState(InvalidRequestStateException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request.getRequestURI(), null);
    }

    // 400 - JSON Parse errors
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleHttpMessageNotReadable(org.springframework.http.converter.HttpMessageNotReadableException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", "Invalid JSON format: " + ex.getMessage(), request.getRequestURI(), null);
    }

    // 400 - IllegalArgumentException
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request.getRequestURI(), null);
    }

    // 400 - @Valid validation failures on @RequestBody DTOs/entities (field-level errors)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleValidationErrors(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fe ->
                fieldErrors.put(fe.getField(), fe.getDefaultMessage())
        );
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Validation Failed", "Invalid request data", request.getRequestURI(), fieldErrors);
    }

    // 400 - wrong type in path variable, e.g. /api/customers/abc instead of a number
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", "Invalid value for parameter '" + ex.getName() + "'", request.getRequestURI(), null);
    }

    // 409 - DB level constraint violation (e.g. unique email race condition)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, "Conflict", "This operation violates a data constraint (e.g. duplicate value)", request.getRequestURI(), null);
    }

    // 401 - wrong email/password at login
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Unauthorized", "Invalid email or password", request.getRequestURI(), null);
    }

    // 401 - disabled/other auth issues, invalid/expired/missing JWT
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleAuthenticationException(AuthenticationException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Unauthorized", "Authentication failed: " + ex.getMessage(), request.getRequestURI(), null);
    }

    // 403 - authenticated but wrong role (e.g. STAFF trying to DELETE)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.FORBIDDEN, "Forbidden", "You do not have permission to perform this action", request.getRequestURI(), null);
    }

    // 500 - catch-all fallback for anything unexpected
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleGenericException(Exception ex, HttpServletRequest request) {
        ex.printStackTrace(); // Log the exception so it's visible in console
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "Something went wrong. Reason: " + ex.getMessage(), request.getRequestURI(), null);
    }
}
