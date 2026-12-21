package ec.edu.ups.gestioneducativa.matricula.controller;

import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.matricula.dto.SeleccionRequest;
import ec.edu.ups.gestioneducativa.matricula.service.SeleccionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/matriculas")
public class SeleccionController {
    private final SeguridadContract seguridad;
    private final SeleccionService servicio;

    public SeleccionController(SeguridadContract seguridad, SeleccionService servicio) {
        this.seguridad = seguridad;
        this.servicio = servicio;
    }

    @io.swagger.v3.oas.annotations.media.Schema(name = "ValidacionMatricula")
    public record Resultado(boolean valida) {}

    @PostMapping("/validaciones")
    @Operation(summary = "RF-18 Validar selección sin reservar cupos",
            description = "Requiere sesión, CSRF y matricula:crear. Las cuentas vinculadas a estudiantes solo validan su propia selección.")
    @ApiResponse(responseCode = "200", description = "Selección válida")
    @ApiResponse(responseCode = "400", description = "Campos inválidos")
    @ApiResponse(responseCode = "401", description = "Sin sesión")
    @ApiResponse(responseCode = "403", description = "Acceso denegado o CSRF inválido")
    @ApiResponse(responseCode = "404", description = "Estudiante, período o grupo inexistente")
    @ApiResponse(responseCode = "409", description = "Duplicado, falta de cupo o choque de sesiones")
    @ApiResponse(responseCode = "422", description = "Período inactivo o incompatible")
    @ApiResponse(responseCode = "503", description = "Catálogo no disponible")
    public ResponseEntity<Resultado> validar(@Valid @RequestBody SeleccionRequest solicitud) {
        var actor = seguridad.usuarioActual().orElse(null);
        if (actor == null || !actor.permite("matricula", "crear")
                || (actor.idEstudiante() != null && !actor.idEstudiante().equals(solicitud.idEstudiante()))) {
            return ResponseEntity.status(403).build();
        }
        servicio.validar(solicitud);
        return ResponseEntity.ok(new Resultado(true));
    }

    @ExceptionHandler(SeleccionService.CatalogoNoDisponible.class)
    public ProblemDetail noDisponible(jakarta.servlet.http.HttpServletRequest request) {
        var error = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Catálogo académico no disponible");
        error.setProperty("path", request.getRequestURI());
        return error;
    }
}
