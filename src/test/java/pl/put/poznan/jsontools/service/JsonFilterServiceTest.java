package pl.put.poznan.jsontools.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import pl.put.poznan.jsontools.transformer.BaseJsonTransformer;
import pl.put.poznan.jsontools.transformer.ExcludeFilterDecorator;
import pl.put.poznan.jsontools.transformer.IncludeFilterDecorator;
import pl.put.poznan.jsontools.transformer.JsonTransformer;

import java.util.Collections;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link JsonFilterService}.
 */
class JsonFilterServiceTest {

    private JsonFilterService service;
    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
    mapper = new ObjectMapper();
    service = new JsonFilterService(mapper, new BaseJsonTransformer(mapper));
}

    // ---------- include ----------

    @Test
    void include_rootLevelMatches() throws Exception {
        JsonNode data = mapper.readTree("{\"a\":1,\"b\":2,\"c\":3}");
        JsonNode result = service.include(data, Set.of("a", "c"));
        assertThat(result.toString()).isEqualTo("{\"a\":1,\"c\":3}");
    }

    @Test
    void include_nestedMatches() throws Exception {
        JsonNode data = mapper.readTree("{\"a\":1,\"b\":{\"a\":2,\"c\":3}}");
        JsonNode result = service.include(data, Set.of("a"));
        assertThat(result.toString()).isEqualTo("{\"a\":1}");
    }

    @Test
    void include_objectsInsideArrays() throws Exception {
        JsonNode data = mapper.readTree("[{\"a\":1,\"b\":2},{\"a\":3,\"c\":4}]");
        JsonNode result = service.include(data, Set.of("a"));
        assertThat(result.toString()).isEqualTo("[{\"a\":1},{\"a\":3}]");
    }

    @Test
    void include_duplicateKeysAtDifferentDepths() throws Exception {
        JsonNode data = mapper.readTree("{\"a\":{\"a\":{\"a\":1,\"b\":2},\"c\":3}}");
        JsonNode result = service.include(data, Set.of("a"));
        assertThat(result.toString()).isEqualTo("{\"a\":{\"a\":{\"a\":1}}}");
    }

    @Test
    void include_emptyProperties_yieldsEmptyObjects() throws Exception {
        JsonNode data = mapper.readTree("{\"a\":1,\"b\":{\"c\":2}}");
        JsonNode result = service.include(data, Collections.emptySet());
        assertThat(result.toString()).isEqualTo("{}");
    }

    @Test
    void include_unknownKeys_doNotError() throws Exception {
        JsonNode data = mapper.readTree("{\"a\":1}");
        JsonNode result = service.include(data, Set.of("nonexistent"));
        assertThat(result.toString()).isEqualTo("{}");
    }

    @Test
    void include_deeplyNested() throws Exception {
        JsonNode data = mapper.readTree("{\"l1\":{\"l2\":{\"l3\":{\"l4\":{\"keep\":1,\"drop\":2}}}}}");
        JsonNode result = service.include(data, Set.of("l1", "l2", "l3", "l4", "keep"));
        assertThat(result.toString()).isEqualTo("{\"l1\":{\"l2\":{\"l3\":{\"l4\":{\"keep\":1}}}}}");
    }

    @Test
    void include_doesNotMutateInput() throws Exception {
        JsonNode data = mapper.readTree("{\"a\":1,\"b\":2}");
        String before = data.toString();
        service.include(data, Set.of("a"));
        assertThat(data.toString()).isEqualTo(before);
    }

    // ---------- exclude ----------

    @Test
    void exclude_rootLevelMatches() throws Exception {
        JsonNode data = mapper.readTree("{\"a\":1,\"b\":2,\"c\":3}");
        JsonNode result = service.exclude(data, Set.of("b"));
        assertThat(result.toString()).isEqualTo("{\"a\":1,\"c\":3}");
    }

    @Test
    void exclude_nestedMatches() throws Exception {
        JsonNode data = mapper.readTree("{\"a\":1,\"b\":{\"a\":2,\"c\":3}}");
        JsonNode result = service.exclude(data, Set.of("a"));
        assertThat(result.toString()).isEqualTo("{\"b\":{\"c\":3}}");
    }

    @Test
    void exclude_objectsInsideArrays() throws Exception {
        JsonNode data = mapper.readTree("[{\"a\":1,\"b\":2},{\"a\":3,\"b\":4}]");
        JsonNode result = service.exclude(data, Set.of("a"));
        assertThat(result.toString()).isEqualTo("[{\"b\":2},{\"b\":4}]");
    }

    @Test
    void exclude_duplicateKeysAtDifferentDepths() throws Exception {
        JsonNode data = mapper.readTree("{\"a\":{\"a\":1,\"b\":2},\"c\":3}");
        JsonNode result = service.exclude(data, Set.of("a"));
        assertThat(result.toString()).isEqualTo("{\"c\":3}");
    }

    @Test
    void exclude_emptyProperties_returnsInputUnchanged() throws Exception {
        JsonNode data = mapper.readTree("{\"a\":1,\"b\":{\"c\":2}}");
        JsonNode result = service.exclude(data, Collections.emptySet());
        assertThat(result.toString()).isEqualTo(data.toString());
    }

    @Test
    void exclude_unknownKeys_ignored() throws Exception {
        JsonNode data = mapper.readTree("{\"a\":1}");
        JsonNode result = service.exclude(data, Set.of("nonexistent"));
        assertThat(result.toString()).isEqualTo("{\"a\":1}");
    }

    @Test
    void exclude_deeplyNested() throws Exception {
        JsonNode data = mapper.readTree("{\"l1\":{\"l2\":{\"l3\":{\"keep\":1,\"drop\":2}}}}}");
        JsonNode result = service.exclude(data, Set.of("drop"));
        assertThat(result.toString()).isEqualTo("{\"l1\":{\"l2\":{\"l3\":{\"keep\":1}}}}");
    }

    @Test
    void exclude_doesNotMutateInput() throws Exception {
        JsonNode data = mapper.readTree("{\"a\":1,\"b\":2}");
        String before = data.toString();
        service.exclude(data, Set.of("a"));
        assertThat(data.toString()).isEqualTo(before);
    }
    @Test
    void decorators_canBeChained() throws Exception {
    ObjectMapper mapper = new ObjectMapper();
    BaseJsonTransformer base = new BaseJsonTransformer(mapper);

    JsonTransformer chain = new ExcludeFilterDecorator(
            new IncludeFilterDecorator(base, Set.of("a", "b"), mapper),
            Set.of("b"),
            mapper);

    String result = chain.transform("{\"a\":1,\"b\":2,\"c\":3}");
    assertThat(result).isEqualTo("{\"a\":1}");
}
}