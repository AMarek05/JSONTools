package pl.put.poznan.jsontools.transformer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.jsontools.exception.InvalidJsonException;
import java.util.Objects;

/**
 * Decorator that minifies valid JSON into a compact single-line string.
 */
public class MinifyDecorator extends JsonTransformerDecorator {

    private static final Logger log = LoggerFactory.getLogger(MinifyDecorator.class);

    private final ObjectMapper objectMapper;

    /**
     * Creates a {@link MinifyDecorator} wrapping another {@link JsonTransformer}.
     *
     * @param wrapped      underlying transformer in the chain
     * @param objectMapper Jackson mapper used to parse and serialize JSON
     */
    public MinifyDecorator(JsonTransformer wrapped, ObjectMapper objectMapper) {
        super(wrapped);
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
    }

    /**
     * Delegates validation/transformation down the chain and serializes JSON without extra whitespace.
     *
     * @param rawJson input JSON payload
     * @return single-line minified JSON string
     */
    @Override
    public String transform(String rawJson) {
        log.debug("MinifyDecorator transforming payload");
        String validated = super.transform(rawJson);
        try {
            JsonNode node = objectMapper.readTree(validated);
            return objectMapper.writeValueAsString(node);
        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("Failed to minify JSON: " + e.getOriginalMessage(), e);
        }
    }
}