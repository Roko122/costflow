package fi.rkrs.costflow.controller;

import fi.rkrs.costflow.dto.response.ErrorResponse;
import fi.rkrs.costflow.exception.ExpenseNotFoundException;
import fi.rkrs.costflow.exception.IncomeNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@ControllerAdvice
public class ExceptionController {

    @ExceptionHandler(ExpenseNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleExpenseNotFound(
            ExpenseNotFoundException exception, HttpServletRequest request) {
        return reject(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler(IncomeNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleIncomeNotFound(
            IncomeNotFoundException exception, HttpServletRequest request) {
        return reject(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException exception, HttpServletRequest request) {
        String details = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        String message = details.isBlank()
                ? "Validation failed for the request."
                : "Validation failed: " + details;
        return reject(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception, HttpServletRequest request) {
        String expectedType = exception.getRequiredType() == null
                ? "a valid value"
                : exception.getRequiredType().getSimpleName();
        String message = "Invalid value for parameter '" + exception.getName()
                + "'. Expected type: " + expectedType + ".";
        return reject(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(
            HttpMessageNotReadableException exception, HttpServletRequest request) {
        log.debug("Could not read request body for {} {}", request.getMethod(), request.getRequestURI(),
                exception);
        String message = "The request body is missing or malformed. "
                + "Provide a valid JSON payload that matches the expected schema.";
        return reject(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(
            NoResourceFoundException exception, HttpServletRequest request) {
        String message = "No resource was found for path '" + request.getRequestURI() + "'.";
        return reject(HttpStatus.NOT_FOUND, message, request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException exception, HttpServletRequest request) {
        String message = "HTTP method " + exception.getMethod()
                + " is not supported for this endpoint." + describeSupportedMethods(exception);
        return reject(HttpStatus.METHOD_NOT_ALLOWED, message, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException exception, HttpServletRequest request) {
        return reject(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(
            Exception exception, HttpServletRequest request) {
        log.error("Unhandled exception for {} {}: {}",
                request.getMethod(), request.getRequestURI(), exception.getMessage(), exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of(HttpStatus.INTERNAL_SERVER_ERROR,
                        "An unexpected internal server error occurred. Please try again later."));
    }

    private ResponseEntity<ErrorResponse> reject(
            HttpStatus status, String message, HttpServletRequest request) {
        log.warn("Request rejected: {} {} -> {} ({})", request.getMethod(), request.getRequestURI(),
                status.value(), message);
        return ResponseEntity.status(status).body(ErrorResponse.of(status, message));
    }

    private static String describeSupportedMethods(HttpRequestMethodNotSupportedException exception) {
        Set<HttpMethod> supportedMethods = exception.getSupportedHttpMethods();
        if (supportedMethods == null || supportedMethods.isEmpty()) {
            return "";
        }
        String allowed = supportedMethods.stream()
                .map(HttpMethod::name)
                .sorted()
                .collect(Collectors.joining(", "));
        return " Allowed methods: " + allowed + ".";
    }
}
