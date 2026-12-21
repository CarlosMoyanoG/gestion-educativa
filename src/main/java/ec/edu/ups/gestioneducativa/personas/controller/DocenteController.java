package ec.edu.ups.gestioneducativa.personas.controller;

import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.personas.dto.CrearDocenteRequest;
import ec.edu.ups.gestioneducativa.personas.dto.FichaDocenteResponse;
import ec.edu.ups.gestioneducativa.personas.dto.GrupoDocenteResponse;
import java.util.List;
import ec.edu.ups.gestioneducativa.personas.service.DocenteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/docentes")
public class DocenteController {

    private final DocenteService service;
    private final SeguridadContract seguridad;

    public DocenteController(
            DocenteService service,
            SeguridadContract seguridad) {
        this.service = service;
        this.seguridad = seguridad;
    }

    // Registrar un docente.
    @PostMapping
    public ResponseEntity<Void> registrarDocente(
            @Valid @RequestBody CrearDocenteRequest request) {

        if (!seguridad.autorizado("personas", "crear")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        service.registrarDocente(request);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // Buscar docentes por apellidos.
    @GetMapping
    public ResponseEntity<List<FichaDocenteResponse>> buscarPorApellidos(
            @RequestParam String apellidos) {

        if (!seguridad.autorizado("personas", "leer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                service.buscarPorApellidos(apellidos));
    }

    // Consultar la ficha de un docente por identificador.
    @GetMapping("/{idDocente}")
    public ResponseEntity<FichaDocenteResponse> buscarPorIdentificador(
            @PathVariable String idDocente) {

        if (!seguridad.autorizado("personas", "leer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                service.buscarPorIdentificador(idDocente));
    }

    // Consultar los grupos de un docente por período lectivo.
    @GetMapping("/{idDocente}/grupos")
    public ResponseEntity<List<GrupoDocenteResponse>> consultarGruposPorPeriodo(
            @PathVariable String idDocente,
            @RequestParam Integer idPeriodo) {

        if (!seguridad.autorizado("personas", "leer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                service.consultarGruposPorPeriodo(idDocente, idPeriodo));
    }
}