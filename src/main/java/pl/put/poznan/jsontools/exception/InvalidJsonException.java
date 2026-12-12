package pl.put.poznan.jsontools.exception;

/**
 * Exception thrown when raw JSON input is null, blank, or syntactically malformed.
 */
public class InvalidJsonException extends RuntimeException {

    /**
     * Creates a new {@link InvalidJsonException} with the given detail message.
     *
     * @param message detail message describing why the JSON input is invalid
     */
    public InvalidJsonException(String message) {
        super(message);
    }

    /**
     * Creates a new {@link InvalidJsonException} with the given detail message and cause.
     *
     * @param message detail message describing why the JSON input is invalid
     * @param cause   underlying parsing exception
     */
    public InvalidJsonException(String message, Throwable cause) {
        super(message, cause);
    }
}
