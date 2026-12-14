package pl.put.poznan.jsontools.transformer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pl.put.poznan.jsontools.exception.InvalidJsonException;

/**
 * Concrete base component in the {@link JsonTransformer} Decorator hierarchy.
 * Validates that the input is non-null, non-blank, syntactically valid JSON and returns it unchanged
 * for downstream decorators to transform.
 */
@Component
public class BaseJsonTransformer implements JsonTransformer {

    /**
     * Logger used to trace base JSON validation.
     */
    private static final Logger log = LoggerFactory.getLogger(BaseJsonTransformer.class);

    /**
     * Jackson {@link ObjectMapper} used for strict JSON syntax validation.
     */
    private final ObjectMapper objectMapper;

    /**
     * Creates a {@link BaseJsonTransformer} backed by the given {@link ObjectMapper}.
     *
     * @param objectMapper Jackson object mapper
     */
    public BaseJsonTransformer(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "ObjectMapper must not be null");
    }

    /**
     * Validates that {@code rawJson} is non-null, non-blank, and syntactically valid JSON,
     * returning the validated JSON string unchanged.
     *
     * @param rawJson raw JSON input string
     * @return the validated JSON string
     * @throws InvalidJsonException if {@code rawJson} is null, blank, or malformed JSON
     */
    @Override
    public String transform(String rawJson) {
        log.debug("Validating raw JSON input (length={})", rawJson == null ? 0 : rawJson.length());
        if (rawJson == null || rawJson.isBlank()) {
            throw new InvalidJsonException("JSON input must not be null or blank");
        }
        try {
            JsonNode parsed = objectMapper.readTree(rawJson);
            log.debug("Validated JSON input of node type {}", parsed.getNodeType());
            return rawJson;
        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("Malformed JSON input: " + e.getOriginalMessage(), e);
        }
    }
}
