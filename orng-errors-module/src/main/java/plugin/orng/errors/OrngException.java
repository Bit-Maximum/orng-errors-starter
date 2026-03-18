package plugin.orng.errors;

import java.net.*;

import lombok.*;
import org.springframework.http.*;
import org.springframework.web.*;

/**
 * Custom exception is used to handle errors in the ORNG plugin
 * by providing detailed error information in RFC 9457 format.
 * See: <a href="https://datatracker.ietf.org/doc/html/rfc9457">...</a>
 */
@Getter
public class OrngException extends ErrorResponseException {

    /**
     * Constructs a new instance of {@code OrngException}
     * with the specified HTTP status code, detail message, and path.
     *
     * @param statusCode The HTTP status code associated with the error.
     * @param detail The human-readable message that may be shown in frontend.
     * @param path The relative path to endpoint that caused the error.
     */
    public OrngException(HttpStatus statusCode, String detail, String path) {
        super(statusCode, problemDetailFrom(statusCode, detail, path), null);
    }

    /**
     * Constructs a new instance of {@code OrngException}
     * with the specified HTTP status code and ProblemDetail object.
     *
     * @param statusCode The HTTP status code associated with the error.
     * @param problemDetail The ProblemDetail object containing information about error.
     */
    public OrngException(HttpStatus statusCode, ProblemDetail problemDetail) {
        super(statusCode, problemDetail, null);
    }

    /**
     * Example of method which is convenient to use in constructor for
     * creating a new {@link ProblemDetail} instance
     * from the specified HTTP status code, message, and path.
     *
     * @param statusCode The HTTP status code associated with the error.
     * @param message The detailed message describing the error.
     * @param path The relative path to endpoint that caused the error.
     *
     * @return A new {@link ProblemDetail} object initialized with the provided parameters.
     */
    private static ProblemDetail problemDetailFrom(
        HttpStatus statusCode,
        String message,
        String path
    ) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(statusCode, message);
        problemDetail.setType(URI.create("about:blank"));
        problemDetail.setTitle("See HTTP Status Code");
        problemDetail.setInstance(URI.create(path));
        return problemDetail;
    }

}
