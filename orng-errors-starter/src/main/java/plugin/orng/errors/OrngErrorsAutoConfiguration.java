package plugin.orng.errors;

import jakarta.annotation.*;
import lombok.extern.slf4j.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.boot.autoconfigure.condition.*;
import org.springframework.boot.autoconfigure.web.servlet.*;
import org.springframework.boot.context.properties.*;
import org.springframework.context.annotation.*;
import org.springframework.http.*;

@Slf4j
@Configuration
@ConditionalOnClass(ProblemDetail.class)
@AutoConfigureAfter(WebMvcAutoConfiguration.class)
@EnableConfigurationProperties(OrngErrorsProperties.class)
@Import({GlobalErrorHandler.class, OrngExceptionMapper.class})
public class OrngErrorsAutoConfiguration {

    @PostConstruct
    public void init() {
        log.info("orng-errors-starter initialised!");
    }

}
