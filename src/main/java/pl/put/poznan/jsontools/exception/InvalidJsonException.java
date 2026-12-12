package pl.put.poznan.jsontools.exception;

/**
 * Exception thrown when raw JSON input is null, blank, or syntactically malformed.
 */
public class InvalidJsonException extends RuntimeException {

    public InvalidJsonException(String message) {
        super(message);
    }

    public InvalidJsonException(String message, Throwable cause) {
        super(message, cause);
    }
}
