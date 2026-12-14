package pl.put.poznan.jsontools.transformer;

import pl.put.poznan.jsontools.exception.InvalidJsonException;

/**
 * Component interface in the Decorator pattern for dynamically composable JSON transformations
 * (such as filtering, minification, and pretty-printing).
 */
public interface JsonTransformer {

    /**
     * Transforms a JSON string according to this transformer's behavior.
     *
     * @param rawJson raw JSON input string
     * @return transformed JSON string
     * @throws InvalidJsonException if the input is null, blank, or syntactically invalid JSON
     */
    String transform(String rawJson);
}
