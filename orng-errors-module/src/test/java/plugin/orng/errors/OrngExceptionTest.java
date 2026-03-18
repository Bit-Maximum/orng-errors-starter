package plugin.orng.errors;

import java.net.*;

import org.springframework.http.*;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class OrngExceptionTest {

    @Test
    void testConstructorWithStatusAndDetail() {
        // Given
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String detail = "Test error message";
        String path = "/test/path";

        // When
        OrngException exception = new OrngException(status, detail, path);

        // Then
        assertEquals(status, exception.getStatusCode());
        assertNotNull(exception.getBody());
        assertEquals(detail, exception.getBody().getDetail());
        assertEquals(URI.create(path), exception.getBody().getInstance());
        assertEquals("See HTTP Status Code", exception.getBody().getTitle());
        assertEquals(URI.create("about:blank"), exception.getBody().getType());
    }

    @Test
    void testConstructorWithProblemDetail() {
        // Given
        HttpStatus status = HttpStatus.NOT_FOUND;
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            status, "Resource not found");
        problemDetail.setType(URI.create("custom:type"));
        problemDetail.setTitle("Custom Title");
        problemDetail.setInstance(URI.create("/api/resource/123"));

        // When
        OrngException exception = new OrngException(status, problemDetail);

        // Then
        assertEquals(status, exception.getStatusCode());
        assertEquals(problemDetail, exception.getBody());
        assertEquals("Resource not found", exception.getBody().getDetail());
        assertEquals("Custom Title", exception.getBody().getTitle());
    }

    @Test
    void testGetBodyReturnsCorrectProblemDetail() {
        // Given
        OrngException exception = new OrngException(
            HttpStatus.BAD_REQUEST,
            "Validation failed",
            "/api/validate"
        );

        // When
        ProblemDetail body = exception.getBody();

        // Then
        assertNotNull(body);
        assertEquals("Validation failed", body.getDetail());
        assertEquals(HttpStatus.BAD_REQUEST.value(), body.getStatus());
    }

}