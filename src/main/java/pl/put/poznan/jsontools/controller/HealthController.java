package pl.put.poznan.jsontools.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Operational healthcheck controller for service monitoring and CI/CD verification.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Health", description = "Service healthcheck endpoint")
public class HealthController {

    /**
     * Service identifier reported in the healthcheck response payload.
     */
    private static final String SERVICE_NAME = "json-tools";

    /**
     * Creates a {@link HealthController} instance.
     */
    public HealthController() {
    }

    /**
     * Returns the current operational status of the JSONTools REST API.
     *
     * @return {@code 200 OK} response containing service health status and UTC timestamp
     */
    @Operation(
            summary = "Healthcheck",
            description = "Returns the current operational status of the JSONTools REST API service."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Service is operational",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = HealthResponse.class)
            )
    )
    @GetMapping(value = "/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<HealthResponse> health() {
        HealthResponse response = new HealthResponse("UP", SERVICE_NAME, Instant.now());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Operational health status payload returned by {@code GET /api/v1/health}.
     *
     * @param status    operational status string (e.g. {@code "UP"})
     * @param service   service identifier
     * @param timestamp UTC timestamp of the health check
     */
    @Schema(description = "Service health status response")
    public record HealthResponse(
            @Schema(description = "Operational status", example = "UP")
            String status,
            @Schema(description = "Service identifier", example = "json-tools")
            String service,
            @Schema(description = "UTC timestamp of the health check", example = "2026-12-08T09:00:00Z")
            Instant timestamp
    ) {
    }
}
