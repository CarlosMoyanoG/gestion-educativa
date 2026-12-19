package ec.edu.ups.gestioneducativa.matricula.controller;

import ec.edu.ups.gestioneducativa.matricula.dto.SeleccionRequest;
import ec.edu.ups.gestioneducativa.matricula.service.SeleccionService;
import ec.edu.ups.gestioneducativa.matricula.service.ConfirmacionService;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.security.access.AccessDeniedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/matriculas")
public class ConfirmacionController {
    private final ConfirmacionService confirmacion;

    public ConfirmacionController(ConfirmacionService confirmacion) {
        this.confirmacion = confirmacion;
    }

    @PostMapping("/confirmaciones")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "RF-19 y RF-20 Confirmar matrícula",
            description = """
                    Requiere sesión, token CSRF y matricula:crear. Las cuentas de estudiantes solo pueden
                    matricularse a sí mismas. Enviar idEstudiante (1 a 20 caracteres), idPeriodo positivo
                    y una lista no vacía de identificadores de grupo positivos y distintos.
                    Se revalida RF-18 y se aplican los rubros vigentes el día de confirmación.
                    """)
    @ApiResponse(responseCode = "201", description = "Matrícula confirmada con identificador, número y fecha")
    @ApiResponse(responseCode = "400", description = "JSON o campos inválidos")
    @ApiResponse(responseCode = "401", description = "Sin sesión válida")
    @ApiResponse(responseCode = "403", description = "CSRF inválido, sin permiso o estudiante ajeno")
    @ApiResponse(responseCode = "404", description = "Estudiante, período o grupo inexistente")
    @ApiResponse(responseCode = "409", description = "Duplicado, cruce de sesiones, falta de cupo o conflicto concurrente")
    @ApiResponse(responseCode = "422", description = "Período inactivo, grupo o rubro incompatible")
    @ApiResponse(responseCode = "500", description = "Error interno")
    @ApiResponse(responseCode = "503", description = "Catálogo, rubros o base de datos no disponibles")
    public ConfirmacionService.Resultado confirmar(@Valid @RequestBody SeleccionRequest solicitud) {
        return confirmacion.confirmar(solicitud);
    }

    @ExceptionHandler({AccessDeniedException.class, ConcurrencyFailureException.class})
    public ProblemDetail conflicto(RuntimeException ex, jakarta.servlet.http.HttpServletRequest request) {
        var error = ex instanceof AccessDeniedException
                ? ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Acceso denegado")
                : ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Conflicto concurrente, vuelva a intentar");
        error.setProperty("path", request.getRequestURI());
        return error;
    }

    @ExceptionHandler(SeleccionService.CatalogoNoDisponible.class)
    public ProblemDetail noDisponible(jakarta.servlet.http.HttpServletRequest request) {
        var error = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Catálogo académico o de rubros no disponible");
        error.setProperty("path", request.getRequestURI());
        return error;
    }
}
