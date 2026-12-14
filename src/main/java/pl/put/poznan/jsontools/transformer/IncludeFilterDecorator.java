package pl.put.poznan.jsontools.transformer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.jsontools.exception.InvalidJsonException;
import java.util.Objects;

/**
 * Decorator that recursively keeps only object properties contained in the given set.
 */

public class IncludeFilterDecorator extends JsonTransformerDecorator {

    private static final Logger log = LoggerFactory.getLogger(IncludeFilterDecorator.class);

    private final Set<String> properties;
    private final ObjectMapper objectMapper;

    /**
     * Creates an include-filter decorator wrapping the given transformer.
     *
     * @param wrapped      wrapped transformer
     * @param properties   property names to retain
     * @param objectMapper Jackson object mapper
     */
    public IncludeFilterDecorator(JsonTransformer wrapped, Set<String> properties, ObjectMapper objectMapper) {
    super(wrapped);
    this.properties = Objects.requireNonNull(properties, "properties must not be null");
    this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
}

    @Override
    public String transform(String rawJson) {
        log.debug("IncludeFilterDecorator.transform invoked, propertyCount={}",
                properties == null ? 0 : properties.size());
        String validated = super.transform(rawJson);
        try {
            JsonNode root = objectMapper.readTree(validated);
            JsonNode filtered = filterInclude(root);
            log.info("Include filter applied, resultType={}", filtered.getNodeType());
            return objectMapper.writeValueAsString(filtered);
        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("Failed to filter JSON: " + e.getOriginalMessage(), e);
        }
    }

    private JsonNode filterInclude(JsonNode node) {
        if (node.isObject()) {
            ObjectNode copy = objectMapper.createObjectNode();
            node.fields().forEachRemaining(entry -> {
                if (properties != null && properties.contains(entry.getKey())) {
                    copy.set(entry.getKey(), filterInclude(entry.getValue()));
                }
            });
            return copy;
        }
        if (node.isArray()) {
            ArrayNode arr = objectMapper.createArrayNode();
            for (JsonNode element : node) {
                arr.add(filterInclude(element));
            }
            return arr;
        }
        return node.deepCopy();
    }
}