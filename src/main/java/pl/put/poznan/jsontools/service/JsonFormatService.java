package pl.put.poznan.jsontools.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.put.poznan.jsontools.exception.InvalidJsonException;

/**
 * Service for strict JSON parsing, minification, and pretty-printing.
 */
@Service
public class JsonFormatService {

    private static final Logger log = LoggerFactory.getLogger(JsonFormatService.class);

    private final ObjectMapper objectMapper;
    private final DefaultPrettyPrinter prettyPrinter;

    /**
     * Creates a {@link JsonFormatService} backed by the given Jackson {@link ObjectMapper}.
     *
     * @param objectMapper Jackson object mapper
     */
    public JsonFormatService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.prettyPrinter = new DefaultPrettyPrinter();
        this.prettyPrinter.indentArraysWith(new DefaultIndenter("  ", "\n"));
        this.prettyPrinter.indentObjectsWith(new DefaultIndenter("  ", "\n"));
    }

    /**
     * Parses raw JSON input into a Jackson {@link JsonNode}.
     *
     * @param rawJson raw JSON string
     * @return parsed JSON tree
     * @throws InvalidJsonException if the input is null, blank, or malformed JSON
     */
    public JsonNode parseJson(String rawJson) {
        log.debug("Parsing raw JSON input (length={})", rawJson == null ? 0 : rawJson.length());
        if (rawJson == null || rawJson.isBlank()) {
            throw new InvalidJsonException("JSON input must not be null or blank");
        }
        try {
            JsonNode node = objectMapper.readTree(rawJson);
            log.debug("Parsed JSON node of type {}", node.getNodeType());
            return node;
        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("Malformed JSON input: " + e.getOriginalMessage());
        }
    }

    /**
     * Minifies a valid JSON string into a single-line compact representation.
     *
     * @param rawJson raw JSON string
     * @return minified JSON string
     * @throws InvalidJsonException if the input is null, blank, or malformed JSON
     */
    public String minify(String rawJson) {
        log.info("Minifying JSON payload");
        JsonNode node = parseJson(rawJson);
        try {
            String minified = objectMapper.writeValueAsString(node);
            log.debug("Minified JSON output length={}", minified.length());
            return minified;
        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("Failed to minify JSON: " + e.getOriginalMessage());
        }
    }

    /**
     * Pretty-prints a valid JSON string with consistent 2-space indentation.
     *
     * @param rawJson raw JSON string
     * @return formatted JSON string
     * @throws InvalidJsonException if the input is null, blank, or malformed JSON
     */
    public String prettify(String rawJson) {
        log.info("Prettifying JSON payload");
        JsonNode node = parseJson(rawJson);
        try {
            String formatted = objectMapper.writer(prettyPrinter).writeValueAsString(node);
            log.debug("Prettified JSON output length={}", formatted.length());
            return formatted;
        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("Failed to prettify JSON: " + e.getOriginalMessage());
        }
    }
}