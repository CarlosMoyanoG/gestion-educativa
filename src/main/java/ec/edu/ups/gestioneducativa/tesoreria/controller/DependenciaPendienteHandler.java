package ec.edu.ups.gestioneducativa.tesoreria.controller;
import ec.edu.ups.gestioneducativa.tesoreria.service.DependenciaPendienteException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DependenciaPendienteHandler {
    @ExceptionHandler(DependenciaPendienteException.class)
    public ProblemDetail manejar(DependenciaPendienteException e,HttpServletRequest request) {
        ProblemDetail p=ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,e.getMessage());
        p.setTitle("Dependencia pendiente"); p.setProperty("path",request.getRequestURI()); return p;
    }
}
