package ec.edu.ups.gestioneducativa.configuracion.controller;

import ec.edu.ups.gestioneducativa.configuracion.dto.ParametroSistemaRespuesta;
import ec.edu.ups.gestioneducativa.configuracion.dto.ParametroSistemaSolicitud;
import ec.edu.ups.gestioneducativa.configuracion.service.ParametroSistemaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/parametros-sistema")
@Tag(name = "Parámetros del sistema", description = "RF-05: versionamiento de parámetros configurables")
public class ParametroSistemaController {
    private final ParametroSistemaService service;

    public ParametroSistemaController(ParametroSistemaService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una versión de parámetro", description = "Registra un valor inmutable con ámbito, clave, versión, fecha y actor autenticado. No define claves de negocio.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Versión de parámetro creada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"), @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado"), @ApiResponse(responseCode = "409", description = "Conflicto concurrente"),
            @ApiResponse(responseCode = "503", description = "Seguridad o auditoría no disponible")})
    public ParametroSistemaRespuesta registrar(@Valid @RequestBody ParametroSistemaSolicitud solicitud) { return service.registrar(solicitud); }

    @GetMapping("/{ambito}/{clave}/vigente")
    @Operation(summary = "Consultar el valor vigente", description = "Devuelve la versión más reciente del ámbito y clave solicitados.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Versión vigente"), @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado"), @ApiResponse(responseCode = "404", description = "Parámetro inexistente"),
            @ApiResponse(responseCode = "503", description = "Seguridad no disponible")})
    public ParametroSistemaRespuesta vigente(@PathVariable String ambito, @PathVariable String clave) { return service.vigente(ambito, clave); }

    @GetMapping("/{ambito}/{clave}/historial")
    @Operation(summary = "Consultar historial de parámetro", description = "Devuelve las versiones de más reciente a más antigua.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Historial de versiones"), @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado"), @ApiResponse(responseCode = "404", description = "Parámetro inexistente"),
            @ApiResponse(responseCode = "503", description = "Seguridad no disponible")})
    public List<ParametroSistemaRespuesta> historial(@PathVariable String ambito, @PathVariable String clave) { return service.historial(ambito, clave); }
}
