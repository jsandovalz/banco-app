package com.bank.exception;

import com.bank.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Manage global exception, convert any error in standard ApiError
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException exception, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND,exception.getMessage(),request,null);
    }

    @ExceptionHandler({DailyLimitExceededException.class, BalanceNotFoundException.class})
    public ResponseEntity<ApiError> handleBusiness(BankException exception,HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST,exception.getMessage(),request,null);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiError> handleDuplicate(DuplicateResourceException exception,HttpServletRequest request) {
        return build(HttpStatus.CONFLICT,exception.getMessage(),request,null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception,HttpServletRequest request) {
        List<String> errors = exception.getBindingResult().getFieldErrors().stream()
                .map((FieldError field) -> field.getField() +": " + field.getDefaultMessage())
                .toList();
        return build(HttpStatus.BAD_REQUEST,"Validation errors",request,errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraint(ConstraintViolationException exception,HttpServletRequest request) {
        List<String> errors = exception.getConstraintViolations().stream()
                .map(v->v.getPropertyPath() +": "+ v.getMessage())
                .toList();
        return build(HttpStatus.BAD_REQUEST, "Validation errors",request,errors);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegal(IllegalArgumentException exception, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST,exception.getMessage(),request,null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAny(Exception exception, HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR,"Internal error : "+exception.getMessage(),request,null);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message,
                                           HttpServletRequest request, List<String> details) {
        ApiError api = new ApiError(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                details);
        return ResponseEntity.status(status).body(api);
    }
}
