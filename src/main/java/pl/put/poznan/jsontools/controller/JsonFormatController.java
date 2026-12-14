package pl.put.poznan.jsontools.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import pl.put.poznan.jsontools.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.jsontools.service.JsonFormatService;

/**
 * REST controller exposing JSON minification and pretty-printing endpoints.
 */
@RestController
@RequestMapping("/api/v1/json")
@Tag(name = "JSON Formatting", description = "Endpoints for JSON minification and pretty-printing")
public class JsonFormatController {

    /**
     * Logger instance for recording formatting request handling.
     */
    private static final Logger log = LoggerFactory.getLogger(JsonFormatController.class);

    /**
     * Service performing strict JSON parsing, minification, and pretty-printing.
     */
    private final JsonFormatService jsonFormatService;

    /**
     * Creates a {@link JsonFormatController} backed by the given {@link JsonFormatService}.
     *
     * @param jsonFormatService service handling JSON formatting
     */
    public JsonFormatController(JsonFormatService jsonFormatService) {
        this.jsonFormatService = jsonFormatService;
    }

    /**
     * Minifies the provided JSON payload into a compact single-line representation.
     *
     * @param rawJson raw JSON request body
     * @return {@code 200 OK} response containing the minified JSON payload
     */
    @Operation(
            summary = "Minify JSON",
            description = "Removes redundant whitespace and line breaks outside string literals, returning a single-line JSON payload."
    )
    @ApiResponse(
            responseCode = "200",
            description = "JSON minified successfully",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(type = "string"),
                    examples = @ExampleObject(value = "{\"name\":\"test\",\"items\":[1,2,3]}")
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid, blank, or malformed JSON input",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )
    )
    @ApiResponse(
            responseCode = "415",
            description = "Unsupported media type",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )
    )
    @PostMapping(
            value = "/minify",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> minify(@RequestBody(required = false) String rawJson) {
        log.info("POST /api/v1/json/minify");
        log.debug("Minify request body length={}", rawJson == null ? 0 : rawJson.length());
        String result = jsonFormatService.minify(rawJson);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(result);
    }

    /**
     * Pretty-prints the provided JSON payload with 2-space indentation.
     *
     * @param rawJson raw JSON request body
     * @return {@code 200 OK} response containing the formatted JSON payload
     */
    @Operation(
            summary = "Prettify JSON",
            description = "Formats valid JSON input with consistent 2-space indentation."
    )
    @ApiResponse(
            responseCode = "200",
            description = "JSON formatted successfully",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(type = "string"),
                    examples = @ExampleObject(value = "{\n  \"name\" : \"test\"\n}")
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid, blank, or malformed JSON input",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class)
            )
    )
    @ApiResponse(
            responseCode = "415",
            description = "Unsupported media type",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ErrorResponse.class)
            )
    )
    @PostMapping(
            value = "/prettify",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> prettify(@RequestBody(required = false) String rawJson) {
        log.info("POST /api/v1/json/prettify");
        log.debug("Prettify request body length={}", rawJson == null ? 0 : rawJson.length());
        String result = jsonFormatService.prettify(rawJson);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(result);
    }
}