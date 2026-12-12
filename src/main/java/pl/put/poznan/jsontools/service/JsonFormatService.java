package pl.put.poznan.jsontools.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

/**
 * Service contract for strict JSON parsing, minification, and pretty-printing.
 * Stub implementation to be completed by Person 2 (issues #6-#13).
 */
@Service
public class JsonFormatService {

    private final ObjectMapper objectMapper;

    /**
     * Creates a {@link JsonFormatService} backed by the given Jackson {@link ObjectMapper}.
     *
     * @param objectMapper Jackson object mapper
     */
    public JsonFormatService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Parses raw JSON input into a Jackson {@link JsonNode}.
     *
     * @param rawJson raw JSON string
     * @return parsed JSON tree
     */
    public JsonNode parseJson(String rawJson) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Minifies a valid JSON string into a single-line compact representation.
     *
     * @param rawJson raw JSON string
     * @return minified JSON string
     */
    public String minify(String rawJson) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Pretty-prints a valid JSON string with consistent 2-space indentation.
     *
     * @param rawJson raw JSON string
     * @return formatted JSON string
     */
    public String prettify(String rawJson) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
