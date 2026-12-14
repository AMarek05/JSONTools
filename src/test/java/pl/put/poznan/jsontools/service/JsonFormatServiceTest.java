package pl.put.poznan.jsontools.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import pl.put.poznan.jsontools.exception.InvalidJsonException;
import pl.put.poznan.jsontools.transformer.BaseJsonTransformer;
import pl.put.poznan.jsontools.transformer.MinifyDecorator;
import pl.put.poznan.jsontools.transformer.PrettifyDecorator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JsonFormatServiceTest {

    private JsonFormatService service;
    private ObjectMapper objectMapper;
    private BaseJsonTransformer baseTransformer;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        baseTransformer = new BaseJsonTransformer(objectMapper);
        service = new JsonFormatService(objectMapper, baseTransformer);
    }

    @Test
    void parseJson_supportsObjectsArraysAndPrimitives() {
        assertThat(service.parseJson("{}").isObject()).isTrue();
        assertThat(service.parseJson("[]").isArray()).isTrue();
        assertThat(service.parseJson("123").isNumber()).isTrue();
        assertThat(service.parseJson("\"text\"").isTextual()).isTrue();
        assertThat(service.parseJson("true").isBoolean()).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\n\t", "{bad}", "{\"a\": }"})
    void parseJson_rejectsNullBlankAndMalformedJson(String invalid) {
        assertThatThrownBy(() -> service.parseJson(invalid))
                .isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void minify_handlesEmptyNestedMixedUnicodeAndPreservesStringWhitespace() {
        assertThat(service.minify("{  } ")).isEqualTo("{}");
        assertThat(service.minify(" [ \n ] ")).isEqualTo("[]");

        String json = """
                {
                  "opis": "Zażółć gęślą jaźń   z odstępami\\ni nową linią",
                  "zagniezdzone": {
                    "tablica": [1, "dwa", true, null, {"k": "v"}]
                  }
                }
                """;

        String minified = service.minify(json);

        assertThat(minified)
                .doesNotContain("\n")
                .doesNotContain("\r")
                .contains("\"opis\":\"Zażółć gęślą jaźń   z odstępami\\ni nową linią\"")
                .contains("\"tablica\":[1,\"dwa\",true,null,{\"k\":\"v\"}]");
    }

    @Test
    void prettify_formatsWithTwoSpaceIndentationAndPreservesStructure() throws Exception {
        String input = "{\"b\":1,\"a\":[true,\"żółć\"]}";

        String pretty = service.prettify(input);

        assertThat(pretty)
                .contains("\n")
                .contains("  ");

        JsonNode originalNode = objectMapper.readTree(input);
        JsonNode prettyNode = objectMapper.readTree(pretty);
        assertThat(prettyNode).isEqualTo(originalNode);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "not-json"})
    void minifyAndPrettify_throwInvalidJsonExceptionForInvalidInput(String invalid) {
        assertThatThrownBy(() -> service.minify(invalid))
                .isInstanceOf(InvalidJsonException.class);
        assertThatThrownBy(() -> service.prettify(invalid))
                .isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void decoratorChain_wrapsBaseTransformerForMinifyAndPrettify() throws Exception {
        String raw = "{ \"b\" : 1 , \"a\" : [ true , \"tekst\" ] }";

        String minified = new MinifyDecorator(baseTransformer, objectMapper).transform(raw);
        String prettified = new PrettifyDecorator(baseTransformer, objectMapper).transform(minified);

        assertThat(minified).isEqualTo("{\"b\":1,\"a\":[true,\"tekst\"]}");
        assertThat(prettified).contains("\n").contains("  ");
        assertThat(objectMapper.readTree(prettified)).isEqualTo(objectMapper.readTree(raw));
    }
}