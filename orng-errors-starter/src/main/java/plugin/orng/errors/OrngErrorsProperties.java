package plugin.orng.errors;

import java.net.*;

import lombok.*;
import org.springframework.boot.context.properties.*;

@Getter
@Setter
@ConfigurationProperties("plugin.orng.errors")
public class OrngErrorsProperties {

    /**
     * Default title for unexpected errors
     */
    private String defaultTitle = "Internal Server Error";

    /**
     * Default type (RFC 9457) for unexpected errors
     */
    private URI defaultType = URI.create("about:blank");

    /**
     * Default detail message for unexpected errors
     */
    private String defaultDetail = "Произошла неожиданная ошибка.";

    /**
     * Default HTTP status for unexpected errors
     */
    private int defaultStatus = 500;

    /**
     * Validation error detail
     */
    private String validationErrorDetail = "Ошибка в одном или нескольких полях.";

    /**
     * Validation error type
     */
    private URI validationErrorType = URI.create("about:blank");

    /**
     * Validation error default field error message
     * used when field with errors doesn't provide message for user
     * e.g. "email" : "Your very informative message"
     */
    private String validationErrorDefaultFieldMessage = "Введите корректные данные";

}
