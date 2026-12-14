package pl.put.poznan.jsontools.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.put.poznan.jsontools.exception.InvalidJsonException;
import pl.put.poznan.jsontools.transformer.BaseJsonTransformer;
import pl.put.poznan.jsontools.transformer.MinifyDecorator;
import pl.put.poznan.jsontools.transformer.PrettifyDecorator;

/**
 * Service providing JSON parsing, minification, and pretty-printing operations.
 */
@Service
public class JsonFormatService {

    private static final Logger log = LoggerFactory.getLogger(JsonFormatService.class);

    private final ObjectMapper objectMapper;
    private final BaseJsonTransformer baseTransformer;

    /**
     * Creates a {@link JsonFormatService} with the required Jackson mapper and base transformer.
     *
     * @param objectMapper    Jackson mapper used for tree parsing
     * @param baseTransformer base JSON transformer validating input payloads
     */
    public JsonFormatService(ObjectMapper objectMapper, BaseJsonTransformer baseTransformer) {
        this.objectMapper = objectMapper;
        this.baseTransformer = baseTransformer;
    }

    /**
     * Parses a raw JSON string into a {@link JsonNode} tree.
     *
     * @param rawJson raw JSON input
     * @return parsed {@link JsonNode}
     */
    public JsonNode parseJson(String rawJson) {
        log.debug("Parsing JSON payload");
        if (rawJson == null || rawJson.isBlank()) {
            throw new InvalidJsonException("JSON payload must not be null or blank");
        }
        try {
            return objectMapper.readTree(rawJson);
        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("Invalid JSON payload: " + e.getOriginalMessage(), e);
        }
    }

    /**
     * Minifies a JSON string into a compact single-line representation.
     *
     * @param rawJson raw JSON input
     * @return minified JSON string
     */
    public String minify(String rawJson) {
        log.info("Minifying JSON payload");
        String result = new MinifyDecorator(baseTransformer, objectMapper).transform(rawJson);
        log.debug("Minified JSON output length={}", result.length());
        return result;
    }

    /**
     * Formats a JSON string with 2-space indentation.
     *
     * @param rawJson raw JSON input
     * @return pretty-printed JSON string
     */
    public String prettify(String rawJson) {
        log.info("Prettifying JSON payload");
        String result = new PrettifyDecorator(baseTransformer, objectMapper).transform(rawJson);
        log.debug("Prettified JSON output length={}", result.length());
        return result;
    }
}