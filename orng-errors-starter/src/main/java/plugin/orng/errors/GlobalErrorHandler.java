package plugin.orng.errors;

import java.net.*;
import java.util.*;

import jakarta.servlet.http.*;
import lombok.*;
import lombok.extern.slf4j.*;
import org.springframework.http.*;
import org.springframework.web.bind.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.*;
import org.springframework.web.servlet.mvc.method.annotation.*;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalErrorHandler extends ResponseEntityExceptionHandler {

    /**
     * Properties block
     */

    private final OrngExceptionMapper mapper;

    private final OrngErrorsProperties properties;

    /**
     * Business exceptions block
     */

    @ExceptionHandler(OrngException.class)
    public ProblemDetail handleOrngException(OrngException ex, HttpServletRequest request) {
        log.error("Application exception: {}", ex.getMessage(), ex);
        ProblemDetail pd = ex.getBody();
        pd.setInstance(URI.create(request.getRequestURI()));
        return pd;
    }

    /**
     * Mapped exceptions block
     * (Not handled by ResponseEntityExceptionHandler)
     */

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleRuntimeException(
        IllegalArgumentException ex,
        HttpServletRequest request
    ) {
        return handleOrngException(mapper.map(ex), request);
    }

    /**
     * Override exceptions block
     * (Poorly handled by ResponseEntityExceptionHandler
     * So we need to create our own realisation and replace default one)
     */

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
        MethodArgumentNotValidException ex,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request
    ) {
        return ResponseEntity.status(status).body(buildValidationError(ex));
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ProblemDetail handleMissingRequestHeader(
        MissingRequestHeaderException ex,
        HttpServletRequest request
    ) {
        if (HttpHeaders.AUTHORIZATION.equalsIgnoreCase(ex.getHeaderName())) {
            ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);
            pd.setTitle("Missing token");
            pd.setDetail("Пользователь не аутентифицирован.");
            pd.setInstance(URI.create(request.getRequestURI()));
            return pd;
        }

        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Missing request header");
        pd.setDetail(ex.getMessage());
        pd.setInstance(URI.create(request.getRequestURI()));
        return pd;
    }

    private ProblemDetail buildValidationError(MethodArgumentNotValidException ex) {
        log.error("DTO Validation exception: {}", ex.getMessage(), ex);

        ProblemDetail problemDetail =
            ProblemDetail.forStatusAndDetail(
                ex.getStatusCode(),
                properties.getValidationErrorDetail()
            );

        problemDetail.setType(properties.getValidationErrorType());
        problemDetail.setTitle("Validation error");
        problemDetail.setInstance(ex.getBody().getInstance());
        problemDetail.setProperty("errors", getValidationErrors(ex));

        return problemDetail;
    }

    private Map<String, String> getValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String message = Objects.toString(
                error.getDefaultMessage(),
                properties.getValidationErrorDefaultFieldMessage()
            );
            errors.put(error.getField(), message);
        });

        return errors;
    }

    /**
     * Unexpected exceptions block
     */

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {

        String errorId = UUID.randomUUID().toString();
        log.error("Unhandled exception [{}]: {}", errorId, ex.getClass(), ex);

        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.valueOf(properties.getDefaultStatus()));
        problemDetail.setType(properties.getDefaultType());
        problemDetail.setTitle(properties.getDefaultTitle());
        problemDetail.setDetail(properties.getDefaultDetail());
        problemDetail.setProperty("errorId", errorId);
        if (ex.getMessage() != null) {
            problemDetail.setProperty("message", ex.getMessage());
        }

        return problemDetail;
    }

}
