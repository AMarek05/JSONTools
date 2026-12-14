package pl.put.poznan.jsontools.transformer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.jsontools.exception.InvalidJsonException;
import java.util.Objects;

/**
 * Decorator that formats valid JSON with 2-space indentation.
 */
public class PrettifyDecorator extends JsonTransformerDecorator {

    private static final Logger log = LoggerFactory.getLogger(PrettifyDecorator.class);

    private final ObjectMapper objectMapper;
    private final ObjectWriter prettyWriter;

    /**
     * Creates a {@link PrettifyDecorator} using a default 2-space pretty printer.
     *
     * @param wrapped      underlying transformer in the chain
     * @param objectMapper Jackson mapper used to parse and serialize JSON
     */
    public PrettifyDecorator(JsonTransformer wrapped, ObjectMapper objectMapper) {
        this(wrapped, objectMapper, createTwoSpacePrettyPrinter());
    }

    /**
     * Creates a {@link PrettifyDecorator} with a custom {@link DefaultPrettyPrinter}.
     *
     * @param wrapped       underlying transformer in the chain
     * @param objectMapper  Jackson mapper used to parse and serialize JSON
     * @param prettyPrinter pretty printer controlling indentation and line breaks
     */
    public PrettifyDecorator(
            JsonTransformer wrapped, ObjectMapper objectMapper, DefaultPrettyPrinter prettyPrinter) {
        super(wrapped);
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
        Objects.requireNonNull(prettyPrinter, "prettyPrinter must not be null");
        this.prettyWriter = this.objectMapper.writer(prettyPrinter);
    }

    /**
     * Delegates validation/transformation down the chain and formats JSON with 2-space indentation.
     *
     * @param rawJson input JSON payload
     * @return formatted multi-line JSON string
     */
    @Override
    public String transform(String rawJson) {
        log.debug("PrettifyDecorator transforming payload");
        String validated = super.transform(rawJson);
        try {
            JsonNode node = objectMapper.readTree(validated);
            return prettyWriter.writeValueAsString(node);
        } catch (JsonProcessingException e) {
            throw new InvalidJsonException("Failed to prettify JSON: " + e.getOriginalMessage(), e);
        }
    }

    private static DefaultPrettyPrinter createTwoSpacePrettyPrinter() {
        DefaultPrettyPrinter printer = new DefaultPrettyPrinter();
        DefaultIndenter indenter = new DefaultIndenter("  ", "\n");
        printer.indentObjectsWith(indenter);
        printer.indentArraysWith(indenter);
        return printer;
    }
}