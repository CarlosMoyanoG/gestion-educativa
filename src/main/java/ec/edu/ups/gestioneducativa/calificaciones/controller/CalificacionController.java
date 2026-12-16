package ec.edu.ups.gestioneducativa.calificaciones.controller;

import ec.edu.ups.gestioneducativa.calificaciones.dto.CalificacionComponenteRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.dto.CalificacionSolicitud;
import ec.edu.ups.gestioneducativa.calificaciones.dto.CalificacionesRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.dto.NotaFinalRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.dto.RectificacionSolicitud;
import ec.edu.ups.gestioneducativa.calificaciones.dto.RectificacionRespuesta;
import ec.edu.ups.gestioneducativa.calificaciones.service.CalificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/matriculas/detalles/{idDetalle}")
@Tag(name = "Calificaciones", description = "Registro, consulta, publicación y cálculo de notas (RF-22 y RF-23)")
public class CalificacionController {
    private final CalificacionService service;

    public CalificacionController(CalificacionService service) { this.service = service; }

    @PutMapping("/calificaciones/{idComponente}")
    @Operation(summary = "Registrar o actualizar una calificación", description = "Disponible al docente vigente asignado al grupo. La nota queda registrada_no_publicada. Entrada: {\"valor\":8.00}. La respuesta incluye el componente, valor y estado.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Calificación guardada"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Docente o permiso no autorizado"),
            @ApiResponse(responseCode = "404", description = "Matrícula, grupo, componente o configuración inexistente"),
            @ApiResponse(responseCode = "409", description = "Acta cerrada, nota publicada o versión incompatible"),
            @ApiResponse(responseCode = "422", description = "Valor fuera de escala"),
            @ApiResponse(responseCode = "503", description = "Seguridad o auditoría no disponible")})
    public CalificacionComponenteRespuesta registrar(@PathVariable Integer idDetalle,
            @PathVariable Integer idComponente, @Valid @RequestBody CalificacionSolicitud solicitud) {
        return service.registrar(idDetalle, idComponente, solicitud);
    }

    @GetMapping("/calificaciones")
    @Operation(summary = "Consultar componentes y calificaciones", description = "Muestra todos los componentes de la versión activa. Para el estudiante propietario, oculta valores no publicados. Ejemplo de componente: {\"idComponente\":1,\"nombre\":\"Parcial\",\"peso\":40,\"valor\":8.00,\"estado\":\"publicada\"}.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Componentes y estados"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado o estudiante ajeno"),
            @ApiResponse(responseCode = "404", description = "Detalle o configuración inexistente"),
            @ApiResponse(responseCode = "503", description = "Seguridad no disponible")})
    public CalificacionesRespuesta consultar(@PathVariable Integer idDetalle) { return service.consultar(idDetalle); }

    @PostMapping("/calificaciones/{idComponente}/publicar")
    @Operation(summary = "Publicar una calificación", description = "No requiere cuerpo. Requiere permiso de coordinación académica; una nota publicada no admite actualización ordinaria. Devuelve el componente con estado publicada.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Calificación publicada"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado"),
            @ApiResponse(responseCode = "404", description = "Calificación o componente inexistente"),
            @ApiResponse(responseCode = "409", description = "Calificación no publicable, acta cerrada o final ya publicada"),
            @ApiResponse(responseCode = "503", description = "Seguridad o auditoría no disponible")})
    public CalificacionComponenteRespuesta publicar(@PathVariable Integer idDetalle, @PathVariable Integer idComponente) {
        return service.publicar(idDetalle, idComponente);
    }

    @PostMapping("/nota-final/calcular")
    @Operation(summary = "Calcular la nota final", description = "No requiere cuerpo. Ejemplo: notas 8 y 9 con pesos 40 y 60 producen 8.60. Calcula con BigDecimal y HALF_UP a dos decimales. Si falta un componente devuelve valor null y estado no_registrada; nunca publica automáticamente.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Nota final calculada o no registrada por componentes faltantes"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado"),
            @ApiResponse(responseCode = "404", description = "Detalle, grupo o configuración inexistente"),
            @ApiResponse(responseCode = "409", description = "Acta cerrada, final publicada o versiones incompatibles"),
            @ApiResponse(responseCode = "422", description = "Pesos o calificaciones inválidos"),
            @ApiResponse(responseCode = "503", description = "Seguridad o auditoría no disponible")})
    public NotaFinalRespuesta calcular(@PathVariable Integer idDetalle) { return service.calcularNotaFinal(idDetalle); }

    @GetMapping("/nota-final")
    @Operation(summary = "Consultar la nota final", description = "Devuelve valor null y estado no_registrada si no hay cálculo. El estudiante propietario solo recibe el valor publicado. Respuesta de ejemplo: {\"idDetalle\":1,\"valor\":8.60,\"estado\":\"publicada\"}.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Estado y valor visible de la nota final"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado o estudiante ajeno"),
            @ApiResponse(responseCode = "404", description = "Detalle inexistente"),
            @ApiResponse(responseCode = "503", description = "Seguridad no disponible")})
    public NotaFinalRespuesta consultarNotaFinal(@PathVariable Integer idDetalle) { return service.consultarNotaFinal(idDetalle); }

    @PostMapping("/nota-final/publicar")
    @Operation(summary = "Publicar la nota final", description = "No requiere cuerpo. Verifica que el cálculo registrado coincide con las calificaciones actuales antes de publicar. Devuelve la nota final con estado publicada.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Nota final publicada"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado"),
            @ApiResponse(responseCode = "404", description = "Detalle o configuración inexistente"),
            @ApiResponse(responseCode = "409", description = "Cálculo ausente o desactualizado, acta cerrada o final ya publicada"),
            @ApiResponse(responseCode = "422", description = "Pesos o calificaciones inválidos"),
            @ApiResponse(responseCode = "503", description = "Seguridad o auditoría no disponible")})
    public NotaFinalRespuesta publicarNotaFinal(@PathVariable Integer idDetalle) {
        return service.publicarNotaFinal(idDetalle);
    }

    @PostMapping("/calificaciones/{idCalificacion}/rectificar")
    @Operation(summary = "Rectificar una calificación", description = "Requiere permiso calificaciones:rectificar, un motivo y un valor dentro de la escala histórica aplicable. Registra valores y actor; deja la calificación no publicada e invalida la nota final afectada.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Rectificación registrada"),
            @ApiResponse(responseCode = "400", description = "Valor o motivo inválido"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado"),
            @ApiResponse(responseCode = "404", description = "Calificación inexistente"),
            @ApiResponse(responseCode = "409", description = "Calificación incompatible o sin valor"),
            @ApiResponse(responseCode = "503", description = "Seguridad o auditoría no disponible")})
    public RectificacionRespuesta rectificarCalificacion(@PathVariable Integer idDetalle,
            @PathVariable Integer idCalificacion, @Valid @RequestBody RectificacionSolicitud solicitud) {
        return service.rectificarCalificacion(idDetalle, idCalificacion, solicitud);
    }

    @PostMapping("/nota-final/rectificar")
    @Operation(summary = "Rectificar la nota final", description = "Registra el motivo y valores; el nuevo valor debe coincidir con el cálculo ponderado vigente y queda sin publicar para una publicación autorizada posterior.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Rectificación de nota final registrada"),
            @ApiResponse(responseCode = "400", description = "Valor o motivo inválido"),
            @ApiResponse(responseCode = "401", description = "Identidad ausente"),
            @ApiResponse(responseCode = "403", description = "Permiso denegado"),
            @ApiResponse(responseCode = "404", description = "Detalle o nota final inexistente"),
            @ApiResponse(responseCode = "409", description = "Componentes faltantes o nuevo valor distinto del cálculo vigente"),
            @ApiResponse(responseCode = "503", description = "Seguridad o auditoría no disponible")})
    public RectificacionRespuesta rectificarNotaFinal(@PathVariable Integer idDetalle,
            @Valid @RequestBody RectificacionSolicitud solicitud) {
        return service.rectificarNotaFinal(idDetalle, solicitud);
    }
}
