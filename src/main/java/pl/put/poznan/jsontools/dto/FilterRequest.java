package pl.put.poznan.jsontools.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.Set;

/**
 * Request DTO for JSON filtering endpoints (include and exclude).
 */
public class FilterRequest {

    @NotNull(message = "Field 'data' must not be null")
    private JsonNode data;

    @NotNull(message = "Field 'properties' must not be null")
    private Set<String> properties;

    public FilterRequest() {
    }

    public FilterRequest(JsonNode data, Set<String> properties) {
        this.data = data;
        this.properties = properties;
    }

    public JsonNode getData() {
        return data;
    }

    public void setData(JsonNode data) {
        this.data = data;
    }

    public Set<String> getProperties() {
        return properties;
    }

    public void setProperties(Set<String> properties) {
        this.properties = properties;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FilterRequest that)) {
            return false;
        }
        return Objects.equals(data, that.data) && Objects.equals(properties, that.properties);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data, properties);
    }

    @Override
    public String toString() {
        return "FilterRequest{data=" + data + ", properties=" + properties + '}';
    }
}
