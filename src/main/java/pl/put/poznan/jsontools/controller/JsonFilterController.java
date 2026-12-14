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

/**
 * REST controller exposing JSON include/exclude filtering endpoints.
 */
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