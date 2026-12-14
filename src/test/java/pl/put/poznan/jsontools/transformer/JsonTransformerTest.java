package pl.put.poznan.jsontools.transformer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import pl.put.poznan.jsontools.exception.InvalidJsonException;

class JsonTransformerTest {

    private ObjectMapper objectMapper;
    private BaseJsonTransformer baseTransformer;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper()
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
        baseTransformer = new BaseJsonTransformer(objectMapper);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "[]", "{\"a\": 1}", "[1, \"two\", true, null]", "42", "\"text\"", "true", "null"})
    void baseTransformerAcceptsValidJsonAndReturnsInputUnchanged(String validJson) {
        assertThat(baseTransformer.transform(validJson)).isEqualTo(validJson);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\n\t", "{broken", "{\"a\": }", "{\"a\":1} trailing"})
    void baseTransformerRejectsNullBlankAndMalformedJson(String invalidJson) {
        assertThatThrownBy(() -> baseTransformer.transform(invalidJson))
                .isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void baseTransformerRejectsNullObjectMapper() {
        assertThatThrownBy(() -> new BaseJsonTransformer(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void decoratorRejectsNullWrappedTransformer() {
        assertThatThrownBy(() -> new PassThroughDecorator(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void decoratorsCanBeChainedDynamically() {
        JsonTransformer pipeline = new UpperCaseKeysStubDecorator(
                new PassThroughDecorator(baseTransformer)
        );

        String result = pipeline.transform("{\"a\":1}");
        assertThat(result).isEqualTo("{\"A\":1}");
    }

    private static final class PassThroughDecorator extends JsonTransformerDecorator {
        PassThroughDecorator(JsonTransformer wrapped) {
            super(wrapped);
        }
    }

    private static final class UpperCaseKeysStubDecorator extends JsonTransformerDecorator {
        UpperCaseKeysStubDecorator(JsonTransformer wrapped) {
            super(wrapped);
        }

        @Override
        public String transform(String rawJson) {
            return super.transform(rawJson).toUpperCase();
        }
    }
}
