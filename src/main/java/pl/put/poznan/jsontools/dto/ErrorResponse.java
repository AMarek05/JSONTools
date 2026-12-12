package pl.put.poznan.jsontools.dto;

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
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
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
