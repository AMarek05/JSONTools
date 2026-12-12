package pl.put.poznan.jsontools.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * Service contract for recursive JSON property filtering (include and exclude).
 * Stub implementation to be completed by Person 3 (issues #15-#21, #29, #30).
 */
@Service
public class JsonFilterService {

    /**
     * Recursively filters the JSON tree keeping only object properties contained in {@code properties}.
     *
     * @param data       input JSON tree
     * @param properties property names to retain
     * @return filtered JSON tree copy
     */
    public JsonNode include(JsonNode data, Set<String> properties) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Recursively filters the JSON tree removing all object properties contained in {@code properties}.
     *
     * @param data       input JSON tree
     * @param properties property names to remove
     * @return filtered JSON tree copy
     */
    public JsonNode exclude(JsonNode data, Set<String> properties) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
