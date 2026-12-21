package ec.edu.ups.gestioneducativa.contabilidad.controller;

import ec.edu.ups.gestioneducativa.common.contract.ComandoCaja;
import ec.edu.ups.gestioneducativa.common.contract.ComandoComprobante;
import ec.edu.ups.gestioneducativa.common.contract.ResultadoCaja;
import ec.edu.ups.gestioneducativa.contabilidad.dto.*;
import ec.edu.ups.gestioneducativa.contabilidad.service.TransaccionCajaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transacciones-caja")
@Tag(name = "Diario de caja", description = "Registro de movimientos y asientos asociados")
public class TransaccionCajaController {
    private final TransaccionCajaService service;

    public TransaccionCajaController(TransaccionCajaService service) { this.service = service; }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Confirmar un ingreso o egreso con asiento contable",
            description = "El UUID hace idempotente la solicitud. El usuario responsable procede del contexto autenticado. Un ingreso marcado como servicio educativo requiere comprobante y debe ser INGRESO.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimiento confirmado o reintento idempotente"),
            @ApiResponse(responseCode = "400", description = "Cuerpo o campos inválidos"),
            @ApiResponse(responseCode = "401", description = "Se requiere una identidad autenticada"),
            @ApiResponse(responseCode = "403", description = "La identidad no tiene permiso contable"),
            @ApiResponse(responseCode = "409", description = "UUID ya usado con contenido incompatible"),
            @ApiResponse(responseCode = "422", description = "Mapeo ausente, cuenta inactiva o regla financiera incumplida"),
            @ApiResponse(responseCode = "503", description = "Seguridad, auditoría o adaptador requerido no disponible")
    })
    public ResultadoCaja confirmar(@Valid @RequestBody RegistrarTransaccionCajaSolicitud solicitud) {
        ComandoComprobante comprobante = solicitud.comprobante() == null ? null : new ComandoComprobante(
                solicitud.comprobante().numero(), solicitud.comprobante().idEstudiante(), solicitud.comprobante().adquirente(),
                solicitud.comprobante().lineas().stream().map(linea -> new ComandoComprobante.Linea(
                        linea.idRubro(), linea.concepto(), linea.valor())).toList(), solicitud.comprobante().total());
        return service.confirmar(new ComandoCaja(solicitud.idTransaccion(), null, solicitud.tipo().name(),
                solicitud.importe(), solicitud.concepto(), solicitud.respaldo()), comprobante,
                Boolean.TRUE.equals(solicitud.servicioEducativo()));
    }

    @GetMapping(value = "/{idTransaccion}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Consultar un movimiento y su asiento")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimiento y asiento encontrados"),
            @ApiResponse(responseCode = "400", description = "UUID inválido"),
            @ApiResponse(responseCode = "401", description = "Se requiere una identidad autenticada"),
            @ApiResponse(responseCode = "403", description = "La identidad no tiene permiso de consulta"),
            @ApiResponse(responseCode = "404", description = "Movimiento inexistente"),
            @ApiResponse(responseCode = "503", description = "Seguridad o datos no disponibles")
    })
    public TransaccionCajaRespuesta consultar(@PathVariable UUID idTransaccion) {
        return service.consultar(idTransaccion);
    }
}
