package pl.put.poznan.jsontools.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.put.poznan.jsontools.exception.InvalidJsonException;
import pl.put.poznan.jsontools.transformer.BaseJsonTransformer;
import pl.put.poznan.jsontools.transformer.ExcludeFilterDecorator;
import pl.put.poznan.jsontools.transformer.IncludeFilterDecorator;

/**
 * Service delegating JSON filtering to the transformer decorator chain.
 */
@Service
public class JsonFilterService {

    private static final Logger log = LoggerFactory.getLogger(JsonFilterService.class);

    private final ObjectMapper objectMapper;
    private final BaseJsonTransformer baseTransformer;

    /**
     * Creates a {@link JsonFilterService} backed by Jackson and the base transformer.
     *
     * @param objectMapper    Jackson object mapper
     * @param baseTransformer base transformer validating JSON syntax
     */
    public JsonFilterService(ObjectMapper objectMapper, BaseJsonTransformer baseTransformer) {
        this.objectMapper = objectMapper;
        this.baseTransformer = baseTransformer;
    }

    /**
     * Recursively filters the JSON tree keeping only object properties contained in {@code properties}.
     *
     * @param data       input JSON tree
     * @param properties property names to retain
     * @return filtered JSON tree copy
     */
    public JsonNode include(JsonNode data, Set<String> properties) {
        log.debug("include filtering invoked, propertyCount={}",
                properties == null ? 0 : properties.size());
        try {
            String raw = objectMapper.writeValueAsString(data);
            String filtered = new IncludeFilterDecorator(baseTransformer, properties, objectMapper)
                    .transform(raw);
            JsonNode result = objectMapper.readTree(filtered);
            log.info("include filtering completed, resultType={}", result.getNodeType());
            return result;
        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("Failed to filter JSON: " + e.getOriginalMessage(), e);
        }
    }

    /**
     * Recursively filters the JSON tree removing all object properties contained in {@code properties}.
     *
     * @param data       input JSON tree
     * @param properties property names to remove
     * @return filtered JSON tree copy
     */
    public JsonNode exclude(JsonNode data, Set<String> properties) {
        log.debug("exclude filtering invoked, propertyCount={}",
                properties == null ? 0 : properties.size());
        try {
            String raw = objectMapper.writeValueAsString(data);
            String filtered = new ExcludeFilterDecorator(baseTransformer, properties, objectMapper)
                    .transform(raw);
            JsonNode result = objectMapper.readTree(filtered);
            log.info("exclude filtering completed, resultType={}", result.getNodeType());
            return result;
        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("Failed to filter JSON: " + e.getOriginalMessage(), e);
        }
    }
}