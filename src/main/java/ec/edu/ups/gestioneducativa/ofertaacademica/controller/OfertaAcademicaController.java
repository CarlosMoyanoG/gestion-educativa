package ec.edu.ups.gestioneducativa.ofertaacademica.controller;

import ec.edu.ups.gestioneducativa.common.contract.SeguridadContract;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.AsignaturaConsultaResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.AsignaturaResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearAsignaturaRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearGrupoRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearNivelRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearPlanEstudioRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.GrupoResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.NivelResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.PlanEstudioResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Asignatura;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Grupo;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Nivel;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.PlanEstudio;
import ec.edu.ups.gestioneducativa.ofertaacademica.service.OfertaAcademicaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.AsignacionDocenteResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearAsignacionDocenteRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.AsignacionDocente;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.CrearSesionRequest;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.SesionResponse;
import ec.edu.ups.gestioneducativa.ofertaacademica.model.Sesion;
import ec.edu.ups.gestioneducativa.ofertaacademica.dto.OfertaPeriodoResponse;


import java.util.List;

@RestController
@RequestMapping("/api/v1/oferta-academica")
public class OfertaAcademicaController {

    private final OfertaAcademicaService service;
    private final SeguridadContract seguridad;

    public OfertaAcademicaController(
            OfertaAcademicaService service,
            SeguridadContract seguridad) {
        this.service = service;
        this.seguridad = seguridad;
    }

    @PostMapping("/planes")
    public ResponseEntity<PlanEstudioResponse> registrarPlan(
            @Valid @RequestBody CrearPlanEstudioRequest request) {

        if (!seguridad.autorizado("ofertaacademica", "crear")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        PlanEstudio plan = service.registrarPlan(request);

        PlanEstudioResponse response = new PlanEstudioResponse(
                plan.getIdPlan(),
                plan.getCodigo(),
                plan.getVigenciaInicio(),
                plan.getVigenciaFin()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/niveles")
    public ResponseEntity<NivelResponse> registrarNivel(
            @Valid @RequestBody CrearNivelRequest request) {

        if (!seguridad.autorizado("ofertaacademica", "crear")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Nivel nivel = service.registrarNivel(request);

        NivelResponse response = new NivelResponse(
                nivel.getIdNivel(),
                nivel.getIdPlan(),
                nivel.getNumero(),
                nivel.getNombre()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/asignaturas")
    public ResponseEntity<AsignaturaResponse> registrarAsignatura(
            @Valid @RequestBody CrearAsignaturaRequest request) {

        if (!seguridad.autorizado("ofertaacademica", "crear")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Asignatura asignatura = service.registrarAsignatura(request);

        AsignaturaResponse response = new AsignaturaResponse(
                asignatura.getIdAsignatura(),
                asignatura.getIdNivel(),
                asignatura.getCodigo(),
                asignatura.getNombre(),
                asignatura.getCargaHoraria()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/grupos")
    public ResponseEntity<GrupoResponse> registrarGrupo(
            @Valid @RequestBody CrearGrupoRequest request) {

        if (!seguridad.autorizado("ofertaacademica", "crear")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Grupo grupo = service.registrarGrupo(request);

        GrupoResponse response = new GrupoResponse(
                grupo.getIdGrupo(),
                grupo.getIdAsignatura(),
                grupo.getIdPeriodo(),
                grupo.getCodigo(),
                grupo.getModalidad(),
                grupo.getCupo(),
                grupo.getCuposDisponibles()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/asignaciones-docentes")
    public ResponseEntity<AsignacionDocenteResponse> registrarAsignacionDocente(
            @Valid @RequestBody CrearAsignacionDocenteRequest request) {

        if (!seguridad.autorizado("ofertaacademica", "crear")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        AsignacionDocente asignacion =
                service.registrarAsignacionDocente(request);

        AsignacionDocenteResponse response = new AsignacionDocenteResponse(
                asignacion.getIdAsignacion(),
                asignacion.getIdGrupo(),
                asignacion.getIdDocente(),
                asignacion.getRol(),
                asignacion.getVigenciaInicio(),
                asignacion.getVigenciaFin()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/sesiones")
    public ResponseEntity<SesionResponse> registrarSesion(
            @Valid @RequestBody CrearSesionRequest request) {

        if (!seguridad.autorizado("ofertaacademica", "crear")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Sesion sesion = service.registrarSesion(request);

        SesionResponse response = new SesionResponse(
                sesion.getIdSesion(),
                sesion.getIdGrupo(),
                sesion.getIdEspacio(),
                sesion.getDiaSemana(),
                sesion.getFechaInicio(),
                sesion.getFechaFin(),
                sesion.getHoraInicio(),
                sesion.getHoraFin(),
                sesion.getPresencial()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/planes/{idPlan}/niveles/{idNivel}/asignaturas")
    public ResponseEntity<List<AsignaturaConsultaResponse>> consultarAsignaturas(
            @PathVariable Integer idPlan,
            @PathVariable Integer idNivel) {

        if (!seguridad.autorizado("ofertaacademica", "leer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<AsignaturaConsultaResponse> asignaturas =
                service.consultarAsignaturas(idPlan, idNivel);

        return ResponseEntity.ok(asignaturas);
    }

    @GetMapping("/periodos/{idPeriodo}/oferta")
    public ResponseEntity<OfertaPeriodoResponse> consultarOfertaPeriodo(
            @PathVariable Integer idPeriodo) {

        if (!seguridad.autorizado("ofertaacademica", "leer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        OfertaPeriodoResponse response =
                service.consultarOfertaPeriodo(idPeriodo);

        return ResponseEntity.ok(response);
    }
}
