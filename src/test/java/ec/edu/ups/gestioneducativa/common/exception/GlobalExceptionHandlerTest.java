package ec.edu.ups.gestioneducativa.common.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    @Test void conflictIsStructuredAndDoesNotExposePersistenceDetails() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/example");
        var problem = handler.conflict(new ConflictException("duplicate"), request);
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(problem.getProperties()).containsEntry("path", "/api/v1/example");
    }
    @Test void unavailableDatabaseMapsToServiceUnavailable() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/health");
        var problem = handler.unavailable(new DatabaseUnavailableException(), request);
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE.value());
    }
    @Test void missingRequiredParameterIsBadRequest() {
        var request = new MockHttpServletRequest("GET", "/api/v1/consulta");
        var problem = handler.badRequest(new MissingServletRequestParameterException("periodo", "String"), request);
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }
    @Test void malformedJsonIsBadRequest() {
        var request = new MockHttpServletRequest("POST", "/api/v1/example");
        var malformed = new HttpMessageNotReadableException("malformed JSON", new MockHttpInputMessage(new byte[0]));
        var problem = handler.badRequest(malformed, request);
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getDetail()).doesNotContain("malformed JSON");
    }
    @Test void unsupportedMethodIsNotReportedAsInternalError() {
        var request = new MockHttpServletRequest("PUT", "/api/v1/health");
        var problem = handler.methodNotAllowed(new HttpRequestMethodNotSupportedException("PUT"), request);
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED.value());
    }
    @Test void unexpectedErrorsDoNotExposeInternalMessage() {
        var request = new MockHttpServletRequest("GET", "/api/v1/example");
        var problem = handler.internal(new IllegalStateException("password or SQL details"), request);
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(problem.getDetail()).doesNotContain("password", "SQL");
    }
}
