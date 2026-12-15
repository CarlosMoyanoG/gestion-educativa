package ec.edu.ups.gestioneducativa.calificaciones.controller;

import ec.edu.ups.gestioneducativa.calificaciones.dto.ConfiguracionEvaluacionRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.dto.ConfiguracionEvaluacionSolicitud;
import ec.edu.ups.gestioneducativa.calificaciones.service.ConfiguracionEvaluacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/grupos/{idGrupo}/configuraciones-evaluacion")
@Tag(name = "Configuración de evaluación", description = "RF-05: escalas, componentes y versiones de evaluación")
public class ConfiguracionEvaluacionController {
    private final ConfiguracionEvaluacionService service;

    public ConfiguracionEvaluacionController(ConfiguracionEvaluacionService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear una versión", description = "Valida componentes y pesos, conserva el historial y activa la nueva versión. Requiere autorización y auditoría.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Versión creada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado"),
            @ApiResponse(responseCode = "404", description = "Grupo inexistente"),
            @ApiResponse(responseCode = "409", description = "Acta cerrada, notas asociadas o conflicto de versión"),
            @ApiResponse(responseCode = "422", description = "Regla de evaluación incumplida"),
            @ApiResponse(responseCode = "503", description = "Seguridad o auditoría no disponible")})
    public ConfiguracionEvaluacionRespuesta crear(@Parameter(description = "Identificador del grupo") @PathVariable Integer idGrupo,
            @Valid @RequestBody ConfiguracionEvaluacionSolicitud solicitud) {
        return service.crearVersion(idGrupo, solicitud);
    }

    @GetMapping("/activa")
    @Operation(summary = "Consultar la configuración activa", description = "Devuelve escalas, componentes y responsable de la versión activa.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Configuración activa"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"), @ApiResponse(responseCode = "403", description = "Permiso denegado"),
            @ApiResponse(responseCode = "404", description = "Grupo o configuración inexistente"), @ApiResponse(responseCode = "503", description = "Seguridad no disponible")})
    public ConfiguracionEvaluacionRespuesta activa(@PathVariable Integer idGrupo) { return service.activa(idGrupo); }

    @GetMapping
    @Operation(summary = "Consultar el historial", description = "Devuelve las versiones existentes del grupo, de más reciente a más antigua.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Historial de versiones"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"), @ApiResponse(responseCode = "403", description = "Permiso denegado"),
            @ApiResponse(responseCode = "404", description = "Grupo inexistente"), @ApiResponse(responseCode = "503", description = "Seguridad no disponible")})
    public List<ConfiguracionEvaluacionRespuesta> historial(@PathVariable Integer idGrupo) { return service.historial(idGrupo); }

    @GetMapping("/{version}")
    @Operation(summary = "Consultar una versión", description = "Las versiones históricas son de solo lectura.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Versión solicitada"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"), @ApiResponse(responseCode = "403", description = "Permiso denegado"),
            @ApiResponse(responseCode = "404", description = "Versión inexistente"), @ApiResponse(responseCode = "503", description = "Seguridad no disponible")})
    public ConfiguracionEvaluacionRespuesta version(@PathVariable Integer idGrupo, @PathVariable Integer version) {
        return service.version(idGrupo, version);
    }
}
