package pl.put.poznan.jsontools.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.jsontools.dto.FilterRequest;
import pl.put.poznan.jsontools.service.JsonFilterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import pl.put.poznan.jsontools.dto.ErrorResponse;

/**
 * REST controller exposing JSON include/exclude filtering endpoints.
 */


@Tag(name = "JSON Filter", description = "Recursive JSON property filtering (include/exclude)")
@RestController
@RequestMapping("/api/v1/json/filter")
public class JsonFilterController {

    private static final Logger log = LoggerFactory.getLogger(JsonFilterController.class);

    private final JsonFilterService jsonFilterService;

    /**
     * Creates a {@link JsonFilterController} backed by {@link JsonFilterService}.
     *
     * @param jsonFilterService JSON filtering service
     */
    public JsonFilterController(JsonFilterService jsonFilterService) {
        this.jsonFilterService = jsonFilterService;
    }

    /**
     * Filters the JSON payload keeping only the specified properties.
     *
     * @param request validated filter request
     * @return filtered JSON payload
     */
    @Operation(
            summary = "Include only specified properties",
            description = "Recursively keeps only object properties contained in the provided set"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filtered JSON returned"),
            @ApiResponse(responseCode = "400", description = "Invalid request or JSON",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "415", description = "Unsupported Content-Type",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(
            path = "/include",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<JsonNode> include(@Valid @RequestBody FilterRequest request) {
        log.info("POST /api/v1/json/filter/include invoked");
        JsonNode result = jsonFilterService.include(request.getData(), request.getProperties());
        log.info("include endpoint completed");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(result);
    }

    /**
     * Filters the JSON payload removing the specified properties.
     *
     * @param request validated filter request
     * @return filtered JSON payload
     */
        @Operation(
            summary = "Exclude specified properties",
            description = "Recursively removes all object properties contained in the provided set"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filtered JSON returned"),
            @ApiResponse(responseCode = "400", description = "Invalid request or JSON",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "415", description = "Unsupported Content-Type",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(
            path = "/exclude",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<JsonNode> exclude(@Valid @RequestBody FilterRequest request) {
        log.info("POST /api/v1/json/filter/exclude invoked");
        JsonNode result = jsonFilterService.exclude(request.getData(), request.getProperties());
        log.info("exclude endpoint completed");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(result);
    }
}