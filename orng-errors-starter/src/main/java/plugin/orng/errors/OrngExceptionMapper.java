package plugin.orng.errors;

import java.time.*;

import lombok.*;
import org.springframework.http.*;
import org.springframework.stereotype.*;

@Component
@RequiredArgsConstructor
public class OrngExceptionMapper {

    private final OrngErrorsProperties properties;

    public OrngException map(IllegalArgumentException cause) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "Запрос некорректен, поскольку выбранные параметры "
            + "указаны неверно или произошла функциональная ошибка.");
        problemDetail.setType(properties.getDefaultType());
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("message", cause.getMessage());

        return new OrngException(HttpStatus.BAD_REQUEST, problemDetail);
    }

}
