package ec.edu.ups.gestioneducativa.calificaciones.controller;

import ec.edu.ups.gestioneducativa.calificaciones.dto.ActaRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.dto.RectificacionRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.service.ActaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/grupos/{idGrupo}/acta")
@Tag(name = "Actas académicas", description = "Consulta y cierre de actas; rectificaciones auditadas (RF-24)")
public class ActaController {
    private final ActaService service;

    public ActaController(ActaService service) { this.service = service; }

    @GetMapping
    @Operation(summary = "Consultar el acta del grupo", description = "Muestra el estado y el número de notas finales ausentes, no publicadas o desactualizadas.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Estado del acta"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado"),
            @ApiResponse(responseCode = "404", description = "Grupo inexistente"),
            @ApiResponse(responseCode = "503", description = "Seguridad no disponible")})
    public ActaRespuesta consultar(@PathVariable Integer idGrupo) { return service.consultar(idGrupo); }

    @PostMapping("/cerrar")
    @Operation(summary = "Cerrar el acta del grupo", description = "Requiere permiso calificaciones:cerrar_acta. Solo cierra cuando todas las matrículas tienen una nota final publicada y vigente. El cierre es irreversible por este endpoint.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Acta cerrada con fecha UTC"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado"),
            @ApiResponse(responseCode = "404", description = "Grupo inexistente"),
            @ApiResponse(responseCode = "409", description = "Notas pendientes, desactualizadas o acta ya cerrada"),
            @ApiResponse(responseCode = "422", description = "Grupo sin matrículas"),
            @ApiResponse(responseCode = "503", description = "Seguridad o auditoría no disponible")})
    public ActaRespuesta cerrar(@PathVariable Integer idGrupo) { return service.cerrar(idGrupo); }

    @GetMapping("/rectificaciones")
    @Operation(summary = "Consultar el historial de rectificaciones", description = "Requiere permiso calificaciones:consultar_rectificaciones. Devuelve los valores anterior y nuevo, motivo, actor, autorizador y fecha.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Historial del grupo"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado"),
            @ApiResponse(responseCode = "404", description = "Grupo inexistente"),
            @ApiResponse(responseCode = "503", description = "Seguridad no disponible")})
    public List<RectificacionRespuesta> historial(@PathVariable Integer idGrupo) {
        return service.historial(idGrupo);
    }
}
