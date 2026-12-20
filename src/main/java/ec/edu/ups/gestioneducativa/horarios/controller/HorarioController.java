
package ec.edu.ups.gestioneducativa.horarios.controller;

import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.horarios.dto.HorarioResponse;
import ec.edu.ups.gestioneducativa.horarios.service.HorarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/horarios")
public class HorarioController {

    private final HorarioService service;
    private final SeguridadContract seguridad;

    public HorarioController(
            HorarioService service,
            SeguridadContract seguridad) {
        this.service = service;
        this.seguridad = seguridad;
    }

    @GetMapping("/estudiantes/{idEstudiante}/periodos/{idPeriodo}")
    public ResponseEntity<HorarioResponse> consultarHorarioEstudiante(
            @PathVariable String idEstudiante,
            @PathVariable Integer idPeriodo) {

        if (!seguridad.autorizado("horarios", "leer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                service.consultarHorarioEstudiante(idEstudiante, idPeriodo));
    }

    @GetMapping("/docentes/{idDocente}/periodos/{idPeriodo}")
    public ResponseEntity<HorarioResponse> consultarHorarioDocente(
            @PathVariable String idDocente,
            @PathVariable Integer idPeriodo) {

        if (!seguridad.autorizado("horarios", "leer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                service.consultarHorarioDocente(idDocente, idPeriodo));
    }

    @GetMapping("/grupos/{idGrupo}/periodos/{idPeriodo}")
    public ResponseEntity<HorarioResponse> consultarHorarioGrupo(
            @PathVariable Integer idGrupo,
            @PathVariable Integer idPeriodo) {

        if (!seguridad.autorizado("horarios", "leer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                service.consultarHorarioGrupo(idGrupo, idPeriodo));
    }
}
