package ec.edu.ups.gestioneducativa.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ProblemDetail problem(HttpStatus status, String title, String detail, HttpServletRequest request) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(status, detail);
        p.setTitle(title);
        p.setType(URI.create("about:blank"));
        p.setProperty("path", request.getRequestURI());
        return p;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail notFound(ResourceNotFoundException e, HttpServletRequest r) {
        return problem(HttpStatus.NOT_FOUND, "Recurso no encontrado", e.getMessage(), r);
    }

    @ExceptionHandler(AuthenticationRequiredException.class)
    public ProblemDetail unauthenticated(AuthenticationRequiredException e, HttpServletRequest r) {
        return problem(HttpStatus.UNAUTHORIZED, "Autenticación requerida", e.getMessage(), r);
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ProblemDetail forbidden(AuthorizationDeniedException e, HttpServletRequest r) {
        return problem(HttpStatus.FORBIDDEN, "Operación no autorizada", e.getMessage(), r);
    }

    @ExceptionHandler(DependencyUnavailableException.class)
    public ProblemDetail dependencyUnavailable(DependencyUnavailableException e, HttpServletRequest r) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Dependencia no disponible", e.getMessage(), r);
    }

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail conflict(ConflictException e, HttpServletRequest r) {
        return problem(HttpStatus.CONFLICT, "Conflicto", e.getMessage(), r);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail rule(BusinessRuleException e, HttpServletRequest r) {
        return problem(HttpStatus.UNPROCESSABLE_ENTITY, "Regla de negocio", e.getMessage(), r);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class,
            HandlerMethodValidationException.class})
    public ProblemDetail validation(Exception e, HttpServletRequest r) {
        ProblemDetail p = problem(HttpStatus.BAD_REQUEST, "Validación fallida", "Uno o más campos no son válidos", r);
        if (e instanceof MethodArgumentNotValidException invalid) {
            Map<String, String> fields = invalid.getBindingResult().getFieldErrors().stream()
                    .collect(Collectors.toMap(x -> x.getField(), x -> x.getDefaultMessage() == null ? "Valor inválido" : x.getDefaultMessage(), (a, b) -> a));
            p.setProperty("fields", fields);
        }
        return p;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class})
    public ProblemDetail badRequest(Exception e, HttpServletRequest r) {
        return problem(HttpStatus.BAD_REQUEST, "Solicitud inválida", "El cuerpo o los parámetros de la solicitud son inválidos", r);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ProblemDetail methodNotAllowed(HttpRequestMethodNotSupportedException e, HttpServletRequest r) {
        return problem(HttpStatus.METHOD_NOT_ALLOWED, "Método no permitido", "El método HTTP no está permitido para esta ruta", r);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ProblemDetail mediaTypeNotSupported(HttpMediaTypeNotSupportedException e, HttpServletRequest r) {
        return problem(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Tipo de contenido no compatible", "El formato enviado no está soportado", r);
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ProblemDetail mediaTypeNotAcceptable(HttpMediaTypeNotAcceptableException e, HttpServletRequest r) {
        return problem(HttpStatus.NOT_ACCEPTABLE, "Formato de respuesta no disponible", "No se puede producir el formato solicitado", r);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail routeNotFound(NoResourceFoundException e, HttpServletRequest r) {
        return problem(HttpStatus.NOT_FOUND, "Ruta no encontrada", "No existe el recurso solicitado", r);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integrity(DataIntegrityViolationException e, HttpServletRequest r) {
        return problem(HttpStatus.CONFLICT, "Conflicto de integridad", "La operación entra en conflicto con los datos existentes", r);
    }

    @ExceptionHandler({DatabaseUnavailableException.class, DataAccessException.class})
    public ProblemDetail unavailable(Exception e, HttpServletRequest r) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Dependencia no disponible", "No se pudo completar la operación por indisponibilidad de datos", r);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail internal(Exception e, HttpServletRequest r) {
        LOG.error("Error inesperado en {} {} ({})", r.getMethod(), r.getRequestURI(), e.getClass().getSimpleName());
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno", "Ocurrió un error inesperado", r);
    }
}
