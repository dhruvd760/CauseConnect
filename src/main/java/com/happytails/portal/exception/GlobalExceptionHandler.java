package com.happytails.portal.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.NOT_FOUND, "Resource Not Found", ex.getMessage(), "RESOURCE_NOT_FOUND", request);
    }

    @ExceptionHandler({DuplicateResourceException.class, DuplicateApplicationException.class})
    public ProblemDetail handleConflict(RuntimeException ex, HttpServletRequest request) {
        String code = ex instanceof DuplicateApplicationException ? "DUPLICATE_APPLICATION" : "DUPLICATE_RESOURCE";
        return buildProblem(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), code, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        return buildProblem(
            HttpStatus.CONFLICT,
            "Data Integrity Conflict",
            "The operation violates a database uniqueness or integrity constraint.",
            "DATA_INTEGRITY_VIOLATION",
            request
        );
    }

    @ExceptionHandler({
        OpportunityExpiredException.class,
        OpportunityCapacityFullException.class,
        BusinessRuleException.class
    })
    public ProblemDetail handleBadRequestBusinessRules(RuntimeException ex, HttpServletRequest request) {
        String code = switch (ex.getClass().getSimpleName()) {
            case "OpportunityExpiredException" -> "OPPORTUNITY_EXPIRED";
            case "OpportunityCapacityFullException" -> "OPPORTUNITY_CAPACITY_FULL";
            default -> "BUSINESS_RULE_VIOLATION";
        };
        return buildProblem(HttpStatus.BAD_REQUEST, "Business Rule Violation", ex.getMessage(), code, request);
    }

    @ExceptionHandler({UnauthorizedAccessException.class, AccessDeniedException.class})
    public ProblemDetail handleForbidden(RuntimeException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.FORBIDDEN, "Forbidden", ex.getMessage(), "ACCESS_DENIED", request);
    }

    @ExceptionHandler(RecaptchaVerificationException.class)
    public ProblemDetail handleRecaptchaFailure(RecaptchaVerificationException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.FORBIDDEN, "reCAPTCHA Verification Failed", ex.getMessage(), "RECAPTCHA_FAILED", request);
    }

    @ExceptionHandler({InvalidTokenException.class, BadCredentialsException.class, AuthenticationException.class})
    public ProblemDetail handleUnauthorized(Exception ex, HttpServletRequest request) {
        String detail = ex instanceof BadCredentialsException
            ? "Invalid email or password."
            : ex.getMessage();
        return buildProblem(HttpStatus.UNAUTHORIZED, "Unauthorized", detail, "UNAUTHORIZED", request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail problem = buildProblem(
            HttpStatus.BAD_REQUEST,
            "Validation Failed",
            "One or more request fields failed validation.",
            "VALIDATION_ERROR",
            request
        );
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        problem.setProperty("fieldErrors", fieldErrors);
        return problem;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        return buildProblem(HttpStatus.BAD_REQUEST, "Validation Failed", ex.getMessage(), "CONSTRAINT_VIOLATION", request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex, HttpServletRequest request) {
        return buildProblem(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Internal Server Error",
            "An unexpected error occurred.",
            "INTERNAL_ERROR",
            request
        );
    }

    private ProblemDetail buildProblem(
        HttpStatus status,
        String title,
        String detail,
        String errorCode,
        HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create("https://api.happytails.org/errors/" + errorCode.toLowerCase()));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", errorCode);
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
