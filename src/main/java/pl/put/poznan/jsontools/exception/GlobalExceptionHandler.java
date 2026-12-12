package pl.put.poznan.jsontools.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.Comparator;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import pl.put.poznan.jsontools.dto.ErrorResponse;

/**
 * Global REST exception handler translating application and framework exceptions into
 * unified {@link ErrorResponse} JSON payloads without leaking stack traces.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Logger used to record unhandled server-side exceptions.
     */
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Creates a {@link GlobalExceptionHandler} instance.
     */
    public GlobalExceptionHandler() {
    }

    /**
     * Handles {@link InvalidJsonException} with {@code 400 Bad Request}.
     *
     * @param ex      thrown exception
     * @param request current HTTP request
     * @return unified error response
     */
    @ExceptionHandler(InvalidJsonException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(
            InvalidJsonException ex,
            HttpServletRequest request
    ) {
        String message = (ex.getMessage() != null && !ex.getMessage().isBlank())
                ? ex.getMessage()
                : "Invalid JSON input";
        return buildResponse(HttpStatus.BAD_REQUEST, message, request);
    }

    /**
     * Handles Jackson {@link JsonProcessingException} with {@code 400 Bad Request}.
     *
     * @param ex      thrown exception
     * @param request current HTTP request
     * @return unified error response
     */
    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<ErrorResponse> handleJsonProcessing(
            JsonProcessingException ex,
            HttpServletRequest request
    ) {
        String detail = ex.getOriginalMessage();
        String message = (detail != null && !detail.isBlank())
                ? "Invalid JSON input: " + detail
                : "Invalid JSON input";
        return buildResponse(HttpStatus.BAD_REQUEST, message, request);
    }

    /**
     * Handles unreadable or malformed request bodies with {@code 400 Bad Request}.
     *
     * @param ex      thrown exception
     * @param request current HTTP request
     * @return unified error response
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        Throwable cause = ex.getMostSpecificCause();
        String message;
        if (cause instanceof JsonProcessingException jpe
                && jpe.getOriginalMessage() != null
                && !jpe.getOriginalMessage().isBlank()) {
            message = "Invalid JSON input: " + jpe.getOriginalMessage();
        } else {
            message = "Malformed or missing request body";
        }
        return buildResponse(HttpStatus.BAD_REQUEST, message, request);
    }

    /**
     * Handles bean validation failures on {@code @Valid} request bodies with {@code 400 Bad Request}.
     *
     * @param ex      thrown exception
     * @param request current HTTP request
     * @return unified error response
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        String message = details.isEmpty()
                ? "Request validation failed"
                : "Validation failed: " + details;
        return buildResponse(HttpStatus.BAD_REQUEST, message, request);
    }

    /**
     * Handles Jakarta {@link ConstraintViolationException} with {@code 400 Bad Request}.
     *
     * @param ex      thrown exception
     * @param request current HTTP request
     * @return unified error response
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        String details = ex.getConstraintViolations().stream()
                .sorted(Comparator.comparing(v -> v.getPropertyPath().toString()))
                .map(this::formatViolation)
                .collect(Collectors.joining("; "));
        String message = details.isEmpty()
                ? "Request validation failed"
                : "Validation failed: " + details;
        return buildResponse(HttpStatus.BAD_REQUEST, message, request);
    }

    /**
     * Handles unsupported {@code Content-Type} headers with {@code 415 Unsupported Media Type}.
     *
     * @param ex      thrown exception
     * @param request current HTTP request
     * @return unified error response
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request
    ) {
        String received = ex.getContentType() != null ? ex.getContentType().toString() : "none";
        String message = "Unsupported Content-Type '" + received + "'. Expected application/json";
        return buildResponse(HttpStatus.UNSUPPORTED_MEDIA_TYPE, message, request);
    }

    /**
     * Handles unsupported HTTP methods with {@code 405 Method Not Allowed}.
     *
     * @param ex      thrown exception
     * @param request current HTTP request
     * @return unified error response
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request
    ) {
        String message = "HTTP method '" + ex.getMethod() + "' is not supported for this endpoint";
        return buildResponse(HttpStatus.METHOD_NOT_ALLOWED, message, request);
    }

    /**
     * Handles missing resources with {@code 404 Not Found}.
     *
     * @param ex      thrown exception
     * @param request current HTTP request
     * @return unified error response
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(
            NoResourceFoundException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, "Requested resource was not found", request);
    }

    /**
     * Catch-all handler returning {@code 500 Internal Server Error} without exposing stack traces.
     *
     * @param ex      unexpected exception
     * @param request current HTTP request
     * @return unified error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Unhandled exception while processing request {}", request.getRequestURI(), ex);
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected internal server error occurred",
                request
        );
    }

    /**
     * Formats a single constraint violation as {@code propertyPath: message}.
     *
     * @param violation constraint violation to format
     * @return formatted violation string
     */
    private String formatViolation(ConstraintViolation<?> violation) {
        return violation.getPropertyPath() + ": " + violation.getMessage();
    }

    /**
     * Builds a JSON {@link ResponseEntity} wrapping a unified {@link ErrorResponse}.
     *
     * @param status  HTTP status code to return
     * @param message human-readable error message
     * @param request current HTTP request used to populate the error path
     * @return response entity with {@code application/json} content type
     */
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request
    ) {
        ErrorResponse body = ErrorResponse.of(status, message, request.getRequestURI());
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}
