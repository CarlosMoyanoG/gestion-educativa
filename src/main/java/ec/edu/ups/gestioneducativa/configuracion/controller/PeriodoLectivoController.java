
package ec.edu.ups.gestioneducativa.configuracion.controller;

import ec.edu.ups.gestioneducativa.common.contract.PeriodoRef;
import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.configuracion.dto.CrearPeriodoRequest;
import ec.edu.ups.gestioneducativa.configuracion.service.PeriodoLectivoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/periodos")
public class PeriodoLectivoController {

    private final PeriodoLectivoService service;
    private final SeguridadContract seguridad;

    public PeriodoLectivoController(
            PeriodoLectivoService service,
            SeguridadContract seguridad) {
        this.service = service;
        this.seguridad = seguridad;
    }

    @PostMapping
    public ResponseEntity<PeriodoRef> registrarPeriodo(
            @Valid @RequestBody CrearPeriodoRequest request) {

        if (!seguridad.autorizado("configuracion", "crear")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        PeriodoRef periodo = service.registrarPeriodo(
                request.codigo(),
                request.fechaInicio(),
                request.fechaFin(),
                request.estado()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(periodo);
    }
}
