package pl.put.poznan.jsontools.transformer;

import java.util.Objects;

/**
 * Abstract base decorator in the {@link JsonTransformer} Decorator hierarchy.
 * Subclasses wrap another {@link JsonTransformer} and apply an additional transformation step
 * on top of the wrapped transformer's output.
 */
public abstract class JsonTransformerDecorator implements JsonTransformer {

    /**
     * Wrapped {@link JsonTransformer} whose output is decorated by this instance.
     */
    protected final JsonTransformer wrapped;

    /**
     * Creates a decorator wrapping the given {@link JsonTransformer}.
     *
     * @param wrapped inner transformer to delegate to
     */
    protected JsonTransformerDecorator(JsonTransformer wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "Wrapped JsonTransformer must not be null");
    }

    /**
     * Delegates transformation to the wrapped {@link JsonTransformer}.
     * Concrete decorators override this method to apply their transformation step.
     *
     * @param rawJson raw JSON input string
     * @return transformed JSON string
     */
    @Override
    public String transform(String rawJson) {
        return wrapped.transform(rawJson);
    }
}
