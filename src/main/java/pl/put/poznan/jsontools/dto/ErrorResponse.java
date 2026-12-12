package pl.put.poznan.jsontools.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import org.springframework.http.HttpStatus;

/**
 * Unified error payload returned by the REST API on client and server errors.
 *
 * @param timestamp UTC timestamp when the error occurred
 * @param status    HTTP status code
 * @param error     HTTP status reason phrase
 * @param message   human-readable error description
 * @param path      request URI path that caused the error
 */
@Schema(description = "Unified API error response payload")
public record ErrorResponse(
        @Schema(description = "UTC timestamp when the error occurred", example = "2026-12-08T09:00:00Z")
        Instant timestamp,
        @Schema(description = "HTTP status code", example = "400")
        int status,
        @Schema(description = "HTTP status reason phrase", example = "Bad Request")
        String error,
        @Schema(description = "Human-readable error description", example = "Invalid JSON input")
        String message,
        @Schema(description = "Request path that caused the error", example = "/api/v1/json/minify")
        String path
) {

    /**
     * Creates an {@link ErrorResponse} timestamped to the current UTC instant.
     *
     * @param status  HTTP status
     * @param message human-readable error description
     * @param path    request URI path that caused the error
     * @return populated error response
     */
    public static ErrorResponse of(HttpStatus status, String message, String path) {
        return new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path
        );
    }
}
